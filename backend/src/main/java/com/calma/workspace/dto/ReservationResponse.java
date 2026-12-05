package com.calma.workspace.dto;

import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.entity.enums.TypeSalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long salleId,
        String salleNom,
        TypeSalle typeSalle,
        NatureReservation nature,
        ModeReservation mode,
        LocalDateTime debut,
        LocalDateTime fin,
        int nombrePersonnes,
        StatutReservation statut,
        LocalDateTime dateCreation,
        /** Prix en dinars, figé à la réservation (US4.1). */
        BigDecimal montant,
        /** true si l'agent de paiement a encaissé la réservation (US4.2). */
        boolean payee,
        boolean modifiable
) {
    public static ReservationResponse from(Reservation r, boolean payee, boolean modifiable) {
        return new ReservationResponse(r.getId(), r.getSalle().getId(), r.getSalle().getNom(),
                r.getSalle().getType(), r.getNature(), r.getMode(), r.getDebut(), r.getFin(),
                r.getNombrePersonnes(), r.getStatut(), r.getDateCreation(), r.getMontant(), payee, modifiable);
    }
}
