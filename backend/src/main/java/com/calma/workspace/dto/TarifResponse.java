package com.calma.workspace.dto;

import com.calma.workspace.entity.Tarif;
import com.calma.workspace.entity.enums.TypeSalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TarifResponse(
        TypeSalle typeSalle,
        BigDecimal tarifHoraire,
        BigDecimal tarifJournalier,
        LocalDateTime dateModification
) {
    public static TarifResponse from(Tarif t) {
        return new TarifResponse(t.getTypeSalle(), t.getTarifHoraire(), t.getTarifJournalier(),
                t.getDateModification());
    }
}
