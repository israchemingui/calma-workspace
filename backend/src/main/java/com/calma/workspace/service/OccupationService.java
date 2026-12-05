package com.calma.workspace.service;

import com.calma.workspace.dto.OccupationResponse;
import com.calma.workspace.dto.OccupationResponse.Indicateurs;
import com.calma.workspace.dto.OccupationResponse.OccupationJour;
import com.calma.workspace.dto.OccupationResponse.OccupationSalle;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * US5.2 : taux d'occupation des salles sur une période.
 * Taux = heures réservées (réservations confirmées) / heures d'ouverture du centre sur la période.
 * Une réservation ne couvre qu'une journée : elle est comptée le jour de son début.
 */
@Service
@RequiredArgsConstructor
public class OccupationService {

    static final int PERIODE_MAX_JOURS = 366;
    private static final int PERIODE_PAR_DEFAUT_JOURS = 7;

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final ReglesReservation regles;

    /** Par défaut : les 7 derniers jours, aujourd'hui inclus. */
    @Transactional(readOnly = true)
    public OccupationResponse occupation(LocalDate debut, LocalDate fin) {
        LocalDate au = fin != null ? fin : (debut != null ? debut.plusDays(PERIODE_PAR_DEFAUT_JOURS - 1)
                : regles.maintenant().toLocalDate());
        LocalDate du = debut != null ? debut : au.minusDays(PERIODE_PAR_DEFAUT_JOURS - 1);
        if (au.isBefore(du)) {
            throw new RegleMetierException("La date de fin doit être postérieure ou égale à la date de début");
        }
        int nombreJours = (int) ChronoUnit.DAYS.between(du, au) + 1;
        if (nombreJours > PERIODE_MAX_JOURS) {
            throw new RegleMetierException("La période ne peut pas dépasser %d jours".formatted(PERIODE_MAX_JOURS));
        }

        List<Reservation> reservations = reservationRepository.findByStatutAndDebutGreaterThanEqualAndDebutLessThan(
                StatutReservation.CONFIRMEE, du.atStartOfDay(), au.plusDays(1).atStartOfDay());
        Map<Long, List<Reservation>> parSalle = reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getSalle().getId()));
        // Salles prises en compte : actives, ou réservées sur la période
        List<Salle> salles = salleRepository.findAllByOrderByNomAsc().stream()
                .filter(s -> s.isActive() || parSalle.containsKey(s.getId()))
                .toList();

        long minutesParJour = Duration.between(regles.props().heureOuverture(), regles.props().heureFermeture())
                .toMinutes();
        long minutesOuvertesParSalle = minutesParJour * nombreJours;

        List<OccupationSalle> occupationSalles = salles.stream()
                .map(s -> new OccupationSalle(s.getId(), s.getNom(), s.getType(), s.isActive(),
                        indicateurs(parSalle.getOrDefault(s.getId(), List.of()), minutesOuvertesParSalle)))
                .toList();

        Map<LocalDate, List<Reservation>> parJour = reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getDebut().toLocalDate()));
        long minutesOuvertesParJour = minutesParJour * salles.size();
        List<OccupationJour> jours = du.datesUntil(au.plusDays(1))
                .map(j -> {
                    List<Reservation> duJour = parJour.getOrDefault(j, List.of());
                    long minutes = minutesReservees(duJour);
                    return new OccupationJour(j, duJour.size(), heures(minutes), taux(minutes, minutesOuvertesParJour));
                })
                .toList();

        return new OccupationResponse(du, au, nombreJours, heures(minutesParJour),
                indicateurs(reservations, minutesOuvertesParSalle * salles.size()), occupationSalles, jours);
    }

    private static Indicateurs indicateurs(List<Reservation> reservations, long minutesOuvertes) {
        long minutes = minutesReservees(reservations);
        BigDecimal chiffreAffaires = reservations.stream()
                .map(Reservation::getMontant)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Indicateurs(reservations.size(), heures(minutes), heures(minutesOuvertes),
                taux(minutes, minutesOuvertes), chiffreAffaires);
    }

    private static long minutesReservees(List<Reservation> reservations) {
        return reservations.stream().mapToLong(r -> Duration.between(r.getDebut(), r.getFin()).toMinutes()).sum();
    }

    /** Heures avec 2 décimales. */
    private static double heures(long minutes) {
        return Math.round(minutes / 60.0 * 100) / 100.0;
    }

    /** Pourcentage avec 1 décimale. */
    static double taux(long minutesReservees, long minutesOuvertes) {
        return minutesOuvertes == 0 ? 0 : Math.round(minutesReservees * 1000.0 / minutesOuvertes) / 10.0;
    }
}
