package com.calma.workspace.service;

import com.calma.workspace.dto.Creneau;
import com.calma.workspace.dto.ReservationRequest;
import com.calma.workspace.dto.ReservationResponse;
import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.ConflitException;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Réservation d'une salle (US3.2), modification et historique (US3.3),
 * annulation (extension facultative).
 */
@Service
@RequiredArgsConstructor
public class ReservationService {

    /** Valeur d'identifiant qui ne correspond à aucune réservation (pas d'exclusion). */
    private static final long AUCUNE = 0L;

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReglesReservation regles;

    @Transactional
    public ReservationResponse reserver(ReservationRequest req, String emailClient) {
        Client client = trouverClient(emailClient);
        Salle salle = verrouillerSalle(req.salleId());
        Creneau creneau = valider(req, salle, client, AUCUNE);

        Reservation r = new Reservation(client, salle, req.nature(), req.mode(),
                creneau.debut(), creneau.fin(), req.nombrePersonnes());
        return versReponse(reservationRepository.save(r));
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
        return versReponse(r);
    }

    @Transactional
    public ReservationResponse annuler(Long id, String emailClient) {
        Reservation r = trouverReservation(id, trouverClient(emailClient));
        verifierModifiable(r);
        r.annuler(regles.maintenant());
        return versReponse(r);
    }

    /** Historique du client, du plus récent au plus ancien, éventuellement filtré par statut. */
    @Transactional(readOnly = true)
    public List<ReservationResponse> historique(String emailClient, StatutReservation statut) {
        Client client = trouverClient(emailClient);
        return reservationRepository.findByClientIdOrderByDebutDesc(client.getId()).stream()
                .filter(r -> statut == null || r.getStatut() == statut)
                .map(this::versReponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse detail(Long id, String emailClient) {
        return versReponse(trouverReservation(id, trouverClient(emailClient)));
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
        if (!estModifiable(r)) {
            throw new RegleMetierException("Une réservation ne peut être modifiée ou annulée que jusqu'à %d h avant son début"
                    .formatted(regles.props().delaiModification().toHours()));
        }
    }

    private ReservationResponse versReponse(Reservation r) {
        return ReservationResponse.from(r, estModifiable(r));
    }

    private Salle verrouillerSalle(Long salleId) {
        return salleRepository.findByIdForUpdate(salleId)
                .orElseThrow(() -> new RessourceIntrouvableException("Salle introuvable : " + salleId));
    }

    /** Un client ne voit que ses propres réservations : celles des autres sont « introuvables ». */
    private Reservation trouverReservation(Long id, Client client) {
        return reservationRepository.findByIdAndClientId(id, client.getId())
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable : " + id));
    }

    private Client trouverClient(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Client.class::isInstance)
                .map(Client.class::cast)
                .orElseThrow(() -> new RessourceIntrouvableException("Client introuvable"));
    }
}
