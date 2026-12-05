package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.ModePaiement;
import jakarta.validation.constraints.NotNull;

/** US4.2 : encaisser une réservation. Le montant est celui de la réservation (paiement intégral). */
public record PaiementRequest(
        @NotNull Long reservationId,
        @NotNull ModePaiement modePaiement
) {
}
