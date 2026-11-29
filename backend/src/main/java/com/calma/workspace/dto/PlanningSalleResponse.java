package com.calma.workspace.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Disponibilités d'une salle pour une date (US3.1).
 * Les créneaux libres tiennent déjà compte du temps de battement et de la durée minimale.
 */
public record PlanningSalleResponse(
        Long salleId,
        String salleNom,
        LocalDate date,
        LocalTime ouverture,
        LocalTime fermeture,
        List<Creneau> occupes,
        List<Creneau> libres
) {
}
