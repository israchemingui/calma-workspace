package com.calma.workspace.dto;

import jakarta.validation.constraints.NotBlank;

/** Identifiants de connexion (US1.2). */
public record ConnexionRequest(
        @NotBlank String email,
        @NotBlank String motDePasse
) {
}
