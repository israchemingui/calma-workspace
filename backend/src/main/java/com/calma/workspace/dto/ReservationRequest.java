package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Demande de réservation (US3.2) ou de modification (US3.3).
 * En mode JOURNEE, heureDebut et heureFin sont ignorées : la salle est réservée
 * de l'ouverture à la fermeture du centre.
 */
public record ReservationRequest(
        @NotNull Long salleId,
        @NotNull NatureReservation nature,
        @NotNull ModeReservation mode,
        @NotNull @FutureOrPresent LocalDate date,
        @JsonFormat(pattern = "HH:mm") LocalTime heureDebut,
        @JsonFormat(pattern = "HH:mm") LocalTime heureFin,
        @NotNull @Min(1) @Max(100) Integer nombrePersonnes
) {
}
