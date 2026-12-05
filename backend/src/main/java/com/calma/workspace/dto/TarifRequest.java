package com.calma.workspace.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** US4.1 : nouveau tarif d'un type de salle, en dinars (3 décimales maximum). */
public record TarifRequest(
        @NotNull @DecimalMin(value = "0.001", message = "doit être strictement positif")
        @DecimalMax("100000") @Digits(integer = 6, fraction = 3) BigDecimal tarifHoraire,
        @NotNull @DecimalMin(value = "0.001", message = "doit être strictement positif")
        @DecimalMax("100000") @Digits(integer = 6, fraction = 3) BigDecimal tarifJournalier
) {
}
