package com.calma.workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** US4.2 : transactions enregistrées sur une journée, avec leur total. */
public record JournalPaiementsResponse(
        LocalDate date,
        int nombre,
        BigDecimal total,
        List<RecuResponse> paiements
) {
}
