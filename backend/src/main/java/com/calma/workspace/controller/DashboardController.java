package com.calma.workspace.controller;

import com.calma.workspace.entity.Paiement;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.repository.AbonnementRepository;
import com.calma.workspace.repository.PaiementRepository;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final DateTimeFormatter HEURE_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final SalleRepository salleRepository;
    private final ReservationRepository reservationRepository;
    private final AbonnementRepository abonnementRepository;
    private final PaiementRepository paiementRepository;

    @GetMapping("/stats")
    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        List<Reservation> toutes = reservationRepository.findAll();
        long totalSalles = salleRepository.count();
        long totalReservations = toutes.size();
        long confirmees = toutes.stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .count();
        long presents = toutes.stream()
                .filter(r -> Boolean.TRUE.equals(r.getPresent()))
                .count();
        long abonnementsActifs = abonnementRepository.count();
        java.math.BigDecimal revenus = paiementRepository.findAll().stream()
                .map(Paiement::getMontant)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        LocalDate aujourdhui = LocalDate.now();
        List<Map<String, Object>> prochainesReservations = toutes.stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .filter(r -> r.getDebut().toLocalDate().equals(aujourdhui))
                .sorted(Comparator.comparing(Reservation::getDebut))
                .limit(5)
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "salleNom", r.getSalle().getNom(),
                        "clientNom", r.getClient().getPrenom() + " " + r.getClient().getNom(),
                        "horaire", r.getDebut().format(HEURE_FMT) + " – " + r.getFin().format(HEURE_FMT),
                        "statut", r.getStatut().name()
                ))
                .toList();

        List<Map<String, Object>> activiteRecente = toutes.stream()
                .sorted(Comparator.comparing(Reservation::getDateCreation).reversed())
                .limit(5)
                .map(r -> {
                    String action = r.getStatut() == StatutReservation.ANNULEE
                            ? "Réservation annulée"
                            : "Nouvelle réservation enregistrée";
                    String detail = r.getSalle().getNom() + " · " + r.getClient().getPrenom() + " " + r.getClient().getNom()
                            + " · " + r.getDebut().format(HEURE_FMT) + "–" + r.getFin().format(HEURE_FMT);
                    return Map.<String, Object>of(
                            "id", r.getId(),
                            "titre", action,
                            "detail", detail,
                            "statut", r.getStatut().name()
                    );
                })
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSalles", totalSalles);
        result.put("totalReservations", totalReservations);
        result.put("reservationsConfirmees", confirmees);
        result.put("presents", presents);
        result.put("abonnementsActifs", abonnementsActifs);
        result.put("revenus", revenus);
        result.put("prochainesReservations", prochainesReservations);
        result.put("activiteRecente", activiteRecente);
        return result;
    }
}
