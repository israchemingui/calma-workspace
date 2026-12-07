package com.calma.workspace.service;

import com.calma.workspace.dto.JournalPaiementsResponse;
import com.calma.workspace.dto.PaiementRequest;
import com.calma.workspace.dto.RecuResponse;
import com.calma.workspace.dto.ReservationCentreResponse;
import com.calma.workspace.entity.Notification;
import com.calma.workspace.entity.Paiement;
import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.ConflitException;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.NotificationRepository;
import com.calma.workspace.repository.PaiementRepository;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** US4.2 : rechercher une réservation, enregistrer son paiement, générer un reçu, suivre les transactions. */
@Service
@RequiredArgsConstructor
public class PaiementService {

    /** Filtres de la recherche de réservations. */
    public enum FiltrePaiement { TOUTES, PAYEES, A_PAYER }

    private static final int MAX_RESULTATS = 50;
    private static final LocalDateTime TOUT_DEBUT = LocalDateTime.of(1970, 1, 1, 0, 0);
    private static final LocalDateTime TOUTE_FIN = LocalDateTime.of(9999, 1, 1, 0, 0);

    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationRepository notificationRepository;
    private final ReglesReservation regles;

    /**
     * Recherche par numéro de réservation, nom / email du client ou nom de salle,
     * éventuellement limitée à une date et à l'état du paiement. 50 résultats au plus, les plus récents d'abord.
     */
    @Transactional(readOnly = true)
    public List<ReservationCentreResponse> rechercher(String texte, LocalDate date, FiltrePaiement filtre) {
        String q = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
        long idExact = q.matches("\\d{1,18}") ? Long.parseLong(q) : -1L;
        LocalDateTime debut = date == null ? TOUT_DEBUT : date.atStartOfDay();
        LocalDateTime fin = date == null ? TOUTE_FIN : date.plusDays(1).atStartOfDay();

        List<Reservation> reservations = reservationRepository.rechercher("%" + q + "%", idExact, debut, fin,
                (filtre == null ? FiltrePaiement.TOUTES : filtre).name(), StatutReservation.CONFIRMEE,
                PageRequest.of(0, MAX_RESULTATS));
        return versReponses(reservations);
    }

    /** Enregistre le paiement intégral d'une réservation confirmée et renvoie le reçu. */
    @Transactional
    public RecuResponse encaisser(PaiementRequest req, String emailAgent) {
        Personnel agent = trouverPersonnel(emailAgent);
        Reservation r = reservationRepository.findByIdForUpdate(req.reservationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable : " + req.reservationId()));
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new RegleMetierException("Une réservation annulée ne peut pas être payée");
        }
        if (paiementRepository.existsByReservationId(r.getId())) {
            throw new ConflitException("La réservation n°%d est déjà payée".formatted(r.getId()));
        }
        if (r.getMontant() == null) {
            throw new RegleMetierException("Le montant de cette réservation n'est pas encore calculé");
        }
        Paiement p = paiementRepository.save(new Paiement(r, r.getMontant(), req.modePaiement(),
                regles.maintenant(), agent));
        notificationRepository.save(new Notification(
                r.getClient().getEmail(),
                "Paiement de %s DT enregistré pour la réservation #%d (reçu %s)."
                        .formatted(r.getMontant(), r.getId(), p.getNumeroRecu())));
        return RecuResponse.from(p);
    }

    @Transactional(readOnly = true)
    public RecuResponse recu(Long paiementId) {
        return paiementRepository.findWithDetailsById(paiementId)
                .map(RecuResponse::from)
                .orElseThrow(() -> new RessourceIntrouvableException("Paiement introuvable : " + paiementId));
    }

    /** Journal des transactions d'une journée (aujourd'hui par défaut). */
    @Transactional(readOnly = true)
    public JournalPaiementsResponse journal(LocalDate date) {
        LocalDate jour = date == null ? regles.maintenant().toLocalDate() : date;
        List<RecuResponse> paiements = paiementRepository
                .findByDatePaiementGreaterThanEqualAndDatePaiementLessThanOrderByDatePaiementDesc(
                        jour.atStartOfDay(), jour.plusDays(1).atStartOfDay())
                .stream().map(RecuResponse::from).toList();
        BigDecimal total = paiements.stream().map(RecuResponse::montant).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new JournalPaiementsResponse(jour, paiements.size(), total, paiements);
    }

    /** Associe à chaque réservation son paiement éventuel (une seule requête). */
    List<ReservationCentreResponse> versReponses(Collection<Reservation> reservations) {
        if (reservations.isEmpty()) {
            return List.of();
        }
        Map<Long, Paiement> paiements = paiementRepository
                .findByReservationIdIn(reservations.stream().map(Reservation::getId).toList()).stream()
                .collect(Collectors.toMap(p -> p.getReservation().getId(), Function.identity()));
        return reservations.stream()
                .map(r -> ReservationCentreResponse.from(r, paiements.get(r.getId())))
                .toList();
    }

    private Personnel trouverPersonnel(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Personnel.class::isInstance)
                .map(Personnel.class::cast)
                .orElseThrow(() -> new RessourceIntrouvableException("Agent introuvable"));
    }
}
