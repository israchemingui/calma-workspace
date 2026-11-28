package com.calma.workspace.service;

import com.calma.workspace.dto.Creneau;
import com.calma.workspace.dto.PlanningSalleResponse;
import com.calma.workspace.dto.SalleResponse;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Consultation des disponibilités par date, créneau et nombre de personnes (US3.1). */
@Service
@RequiredArgsConstructor
public class DisponibiliteService {

    private final SalleRepository salleRepository;
    private final ReservationRepository reservationRepository;
    private final ReglesReservation regles;

    /**
     * Salles actives libres sur le créneau demandé (temps de battement inclus).
     * Sans heureDebut ni heureFin, recherche sur toute la journée.
     */
    @Transactional(readOnly = true)
    public List<SalleResponse> sallesDisponibles(LocalDate date, LocalTime heureDebut, LocalTime heureFin,
                                                 Integer nombrePersonnes, NatureReservation nature) {
        ModeReservation mode = (heureDebut == null && heureFin == null) ? ModeReservation.JOURNEE : ModeReservation.HEURE;
        Creneau recherche = regles.avecBattement(regles.calculerCreneau(mode, date, heureDebut, heureFin));
        Set<Long> occupees = new HashSet<>(reservationRepository.findSallesOccupees(
                StatutReservation.CONFIRMEE, recherche.debut(), recherche.fin()));

        return salleRepository.findAllByOrderByNomAsc().stream()
                .filter(Salle::isActive)
                .filter(s -> !occupees.contains(s.getId()))
                .filter(s -> nombrePersonnes == null || s.getCapacite() >= nombrePersonnes)
                .filter(s -> nature == null || s.getType().accepte(nature))
                .map(SalleResponse::from)
                .toList();
    }

    /** Créneaux occupés et créneaux encore réservables d'une salle pour une journée. */
    @Transactional(readOnly = true)
    public PlanningSalleResponse planning(Long salleId, LocalDate date, boolean inclureInactives) {
        Salle salle = salleRepository.findById(salleId)
                .filter(s -> s.isActive() || inclureInactives)
                .orElseThrow(() -> new RessourceIntrouvableException("Salle introuvable : " + salleId));

        var props = regles.props();
        LocalDateTime ouverture = date.atTime(props.heureOuverture());
        LocalDateTime fermeture = date.atTime(props.heureFermeture());

        List<Reservation> reservations = reservationRepository.findOccupationsSalle(
                salleId, StatutReservation.CONFIRMEE, ouverture, fermeture);
        List<Creneau> occupes = reservations.stream()
                .map(r -> new Creneau(r.getDebut(), r.getFin()))
                .toList();

        List<Creneau> libres = new ArrayList<>();
        if (salle.isActive()) {
            LocalDateTime curseur = ouverture;
            LocalDateTime maintenant = regles.maintenant();
            if (maintenant.isAfter(curseur)) {
                curseur = regles.arrondirSup(maintenant);
            }
            for (Creneau occupe : occupes) {
                LocalDateTime limite = regles.arrondirInf(occupe.debut().minus(props.battement()));
                ajouterSiSuffisant(libres, curseur, limite, props.dureeMin());
                LocalDateTime apres = regles.arrondirSup(occupe.fin().plus(props.battement()));
                if (apres.isAfter(curseur)) {
                    curseur = apres;
                }
            }
            ajouterSiSuffisant(libres, curseur, fermeture, props.dureeMin());
        }
        return new PlanningSalleResponse(salle.getId(), salle.getNom(), date,
                props.heureOuverture(), props.heureFermeture(), occupes, libres);
    }

    private static void ajouterSiSuffisant(List<Creneau> libres, LocalDateTime debut, LocalDateTime fin,
                                           Duration dureeMin) {
        if (Duration.between(debut, fin).compareTo(dureeMin) >= 0) {
            libres.add(new Creneau(debut, fin));
        }
    }
}
