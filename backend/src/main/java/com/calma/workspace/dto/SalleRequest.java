package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.TypeSalle;
import jakarta.validation.constraints.*;

import java.util.Set;

/** Création / modification d'une salle par le gérant (US2.2, US2.3). */
public record SalleRequest(
        @NotBlank @Size(max = 50) String nom,
        @Size(max = 500) String description,
        @NotNull TypeSalle type,
        @NotNull @Min(1) @Max(100) Integer capacite,
        Set<Long> equipementIds
) {
}
