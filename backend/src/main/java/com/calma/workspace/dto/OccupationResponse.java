package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.TypeSalle;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * US5.2 : occupation des salles sur une période [debut, fin] (dates incluses).
 * Taux d'occupation = heures réservées / heures d'ouverture du centre, en %.
 */
public record OccupationResponse(
        LocalDate debut,
        LocalDate fin,
        int nombreJours,
        double heuresOuverturesParJour,
        Indicateurs global,
        List<OccupationSalle> salles,
        List<OccupationJour> jours
) {
    public record Indicateurs(int nombreReservations, double heuresReservees, double heuresOuvertes,
                              double tauxOccupation, BigDecimal chiffreAffaires) {
    }

    public record OccupationSalle(Long salleId, String salleNom, TypeSalle type, boolean active,
                                  Indicateurs indicateurs) {
    }

    /** Taux d'occupation global (toutes salles) pour chaque jour de la période. */
    public record OccupationJour(LocalDate date, int nombreReservations, double heuresReservees,
                                 double tauxOccupation) {
    }
}
