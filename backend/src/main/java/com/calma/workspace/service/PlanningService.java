package com.calma.workspace.service;

import com.calma.workspace.dto.PlanningJourResponse;
import com.calma.workspace.dto.PlanningJourResponse.SallePlanning;
import com.calma.workspace.dto.ReservationCentreResponse;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * US5.1 : planning quotidien de l'agent de suivi, salle par salle, filtrable par salle.
 * Chaque réservation porte les coordonnées du client et l'état de son paiement.
 */
@Service
@RequiredArgsConstructor
public class PlanningService {

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final PaiementService paiementService;
    private final ReglesReservation regles;

    /**
     * @param date             jour affiché (aujourd'hui par défaut)
     * @param salleId          facultatif : n'afficher que cette salle
     * @param inclureAnnulees  afficher aussi les réservations annulées
     */
    @Transactional(readOnly = true)
    public PlanningJourResponse planning(LocalDate date, Long salleId, boolean inclureAnnulees) {
        LocalDate jour = date == null ? regles.maintenant().toLocalDate() : date;

        List<Reservation> reservations = reservationRepository
                .findPlanning(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay()).stream()
                .filter(r -> salleId == null || r.getSalle().getId().equals(salleId))
                .filter(r -> inclureAnnulees || r.getStatut() == StatutReservation.CONFIRMEE)
                .toList();
        Map<Long, List<ReservationCentreResponse>> parSalle = paiementService.versReponses(reservations).stream()
                .collect(Collectors.groupingBy(ReservationCentreResponse::salleId));

        List<Salle> salles;
        if (salleId != null) {
            salles = List.of(salleRepository.findById(salleId)
                    .orElseThrow(() -> new RessourceIntrouvableException("Salle introuvable : " + salleId)));
        } else {
            // Salles actives, plus les salles désactivées qui ont encore des réservations ce jour-là
            salles = salleRepository.findAllByOrderByNomAsc().stream()
                    .filter(s -> s.isActive() || parSalle.containsKey(s.getId()))
                    .toList();
        }

        List<SallePlanning> lignes = salles.stream()
                .map(s -> new SallePlanning(s.getId(), s.getNom(), s.getType(), s.getCapacite(), s.isActive(),
                        parSalle.getOrDefault(s.getId(), List.of())))
                .toList();
        List<Reservation> confirmees = reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .toList();
        var props = regles.props();
        return new PlanningJourResponse(jour, props.heureOuverture(), props.heureFermeture(),
                confirmees.size(), confirmees.stream().mapToInt(Reservation::getNombrePersonnes).sum(), lignes);
    }
}
