package com.calma.workspace.dto;

import com.calma.workspace.entity.enums.TypeProfil;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Données du formulaire de création de compte client (US1.1). */
public record InscriptionClientRequest(
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 100, message = "doit contenir au moins 8 caractères") String motDePasse,
        @Size(max = 20) String telephone,
        @NotNull TypeProfil typeProfil,
        @Past LocalDate dateNaissance,
        @Size(max = 100) String etablissement
) {
}
