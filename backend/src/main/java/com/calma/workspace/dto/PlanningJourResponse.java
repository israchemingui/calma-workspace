package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.TypeSalle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** US5.1 : planning d'une journée, salle par salle. */
public record PlanningJourResponse(
        LocalDate date,
        LocalTime ouverture,
        LocalTime fermeture,
        /** Réservations confirmées du jour (hors annulées). */
        int nombreReservations,
        /** Personnes attendues au total (réservations confirmées). */
        int nombrePersonnes,
        List<SallePlanning> salles
) {
    public record SallePlanning(
            Long salleId,
            String salleNom,
            TypeSalle type,
            int capacite,
            boolean active,
            List<ReservationCentreResponse> reservations
    ) {
    }
}
