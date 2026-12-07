package com.calma.workspace.service;

import com.calma.workspace.dto.Creneau;
import com.calma.workspace.dto.ReservationRequest;
import com.calma.workspace.dto.ReservationResponse;
import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Notification;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.ConflitException;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.NotificationRepository;
import com.calma.workspace.repository.PaiementRepository;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Réservation d'une salle (US3.2), modification et historique (US3.3),
 * annulation (extension facultative). Le prix est calculé à chaque réservation
 * ou modification (US4.1) ; une réservation payée n'est plus modifiable par le client (US4.2).
 */
@Service
@RequiredArgsConstructor
public class ReservationService {

    /** Valeur d'identifiant qui ne correspond à aucune réservation (pas d'exclusion). */
    private static final long AUCUNE = 0L;

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PaiementRepository paiementRepository;
    private final NotificationRepository notificationRepository;
    private final ReglesReservation regles;
    private final TarificationService tarification;

    @Transactional
    public ReservationResponse reserver(ReservationRequest req, String emailClient) {
        Client client = trouverClient(emailClient);
        Salle salle = verrouillerSalle(req.salleId());
        Creneau creneau = valider(req, salle, client, AUCUNE);

        Reservation r = new Reservation(client, salle, req.nature(), req.mode(),
                creneau.debut(), creneau.fin(), req.nombrePersonnes());
        r.setMontant(tarification.calculerPrix(salle.getType(), req.mode(), creneau.debut(), creneau.fin()));
        Reservation saved = reservationRepository.save(r);
        notificationRepository.save(new Notification(
                client.getEmail(),
                "Réservation #%d confirmée : %s le %s (%s – %s)."
                        .formatted(saved.getId(), salle.getNom(),
                                saved.getDebut().toLocalDate(),
                                saved.getDebut().toLocalTime(),
                                saved.getFin().toLocalTime())));
        return versReponse(saved, false);
    }

    @Transactional
    public ReservationResponse modifier(Long id, ReservationRequest req, String emailClient) {
        Client client = trouverClient(emailClient);
        Reservation r = trouverReservation(id, client);
        verifierModifiable(r);
        Salle salle = verrouillerSalle(req.salleId());
        Creneau creneau = valider(req, salle, client, r.getId());

        r.setSalle(salle);
        r.setNature(req.nature());
        r.setMode(req.mode());
        r.setDebut(creneau.debut());
        r.setFin(creneau.fin());
        r.setNombrePersonnes(req.nombrePersonnes());
        r.setMontant(tarification.calculerPrix(salle.getType(), req.mode(), creneau.debut(), creneau.fin()));
        return versReponse(r, false);
    }

    @Transactional
    public ReservationResponse annuler(Long id, String emailClient) {
        Reservation r = trouverReservation(id, trouverClient(emailClient));
        verifierModifiable(r);
        r.annuler(regles.maintenant());
        notificationRepository.save(new Notification(
                r.getClient().getEmail(),
                "Réservation #%d annulée (%s)."
                        .formatted(r.getId(), r.getSalle().getNom())));
        return versReponse(r, false);
    }

    /** Historique du client, du plus récent au plus ancien, éventuellement filtré par statut. */
    @Transactional(readOnly = true)
    public List<ReservationResponse> historique(String emailClient, StatutReservation statut) {
        Client client = trouverClient(emailClient);
        List<Reservation> reservations = reservationRepository.findByClientIdOrderByDebutDesc(client.getId()).stream()
                .filter(r -> statut == null || r.getStatut() == statut)
                .toList();
        Set<Long> payees = new HashSet<>();
        if (!reservations.isEmpty()) {
            paiementRepository.findByReservationIdIn(reservations.stream().map(Reservation::getId).toList())
                    .forEach(p -> payees.add(p.getReservation().getId()));
        }
        return reservations.stream()
                .map(r -> versReponse(r, payees.contains(r.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse detail(Long id, String emailClient) {
        Reservation r = trouverReservation(id, trouverClient(emailClient));
        return versReponse(r, paiementRepository.existsByReservationId(r.getId()));
    }

    // ------------------------------------------------------------------

    /** Applique toutes les règles et renvoie le créneau validé. */
    private Creneau valider(ReservationRequest req, Salle salle, Client client, long exclureId) {
        Creneau creneau = regles.calculerCreneau(req.mode(), req.date(), req.heureDebut(), req.heureFin());
        regles.verifierCompatibilite(salle, req.nature(), req.nombrePersonnes());

        Creneau avecBattement = regles.avecBattement(creneau);
        if (reservationRepository.compterConflitsSalle(salle.getId(), StatutReservation.CONFIRMEE,
                avecBattement.debut(), avecBattement.fin(), exclureId) > 0) {
            throw new ConflitException(("La salle « %s » est déjà réservée sur ce créneau "
                    + "(un battement de %d min est requis entre deux réservations)")
                    .formatted(salle.getNom(), regles.props().battement().toMinutes()));
        }
        if (reservationRepository.compterConflitsClient(client.getId(), StatutReservation.CONFIRMEE,
                creneau.debut(), creneau.fin(), exclureId) > 0) {
            throw new ConflitException("Vous avez déjà une réservation qui chevauche ce créneau");
        }
        return creneau;
    }

    private boolean estModifiable(Reservation r) {
        return r.getStatut() == StatutReservation.CONFIRMEE
                && regles.maintenant().isBefore(r.getDebut().minus(regles.props().delaiModification()));
    }

    private void verifierModifiable(Reservation r) {
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new RegleMetierException("Cette réservation est annulée");
        }
        if (paiementRepository.existsByReservationId(r.getId())) {
            throw new RegleMetierException(
                    "Cette réservation est déjà payée : adressez-vous à l'accueil pour la modifier ou l'annuler");
        }
        if (!estModifiable(r)) {
            throw new RegleMetierException("Une réservation ne peut être modifiée ou annulée que jusqu'à %d h avant son début"
                    .formatted(regles.props().delaiModification().toHours()));
        }
    }

    private ReservationResponse versReponse(Reservation r, boolean payee) {
        return ReservationResponse.from(r, payee, !payee && estModifiable(r));
    }

    @Transactional
    public ReservationResponse marquerPresence(Long id, boolean present) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable : " + id));
        r.setPresent(present);
        return versReponse(reservationRepository.save(r), paiementRepository.existsByReservationId(r.getId()));
    }

    private Salle verrouillerSalle(Long salleId) {
        return salleRepository.findByIdForUpdate(salleId)
                .orElseThrow(() -> new RessourceIntrouvableException("Salle introuvable : " + salleId));
    }

    /** Un client ne voit que ses propres réservations : celles des autres sont « introuvables ». */
    /**
     * Charge la réservation du client en la verrouillant : un paiement simultané (PaiementService.encaisser,
     * même verrou) attend la fin de la modification / annulation, et inversement.
     */
    private Reservation trouverReservation(Long id, Client client) {
        return reservationRepository.findByIdForUpdate(id)
                .filter(r -> r.getClient().getId().equals(client.getId()))
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable : " + id));
    }

    private Client trouverClient(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Client.class::isInstance)
                .map(Client.class::cast)
                .orElseThrow(() -> new RessourceIntrouvableException("Client introuvable"));
    }
}
