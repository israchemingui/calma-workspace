package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.Role;
import jakarta.validation.constraints.*;

/**
 * DTO de création d'un compte agent par le gérant (Ticket Jira : CWP-3 / US1.3).
 *
 * @author Eya Kilani
 */
public record CreationPersonnelRequest(
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 100, message = "doit contenir au moins 8 caractères") String motDePasse,
        @Size(max = 20) String telephone,
        @NotNull Role role
) {
}
