package com.calma.workspace.dto;

import com.calma.workspace.entity.Client;
import com.calma.workspace.entity.Personnel;
import com.calma.workspace.entity.Utilisateur;
import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.entity.enums.TypeProfil;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vue publique d'un compte : ne contient jamais le mot de passe. */
public record UtilisateurResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        Role role,
        boolean actif,
        LocalDateTime dateCreation,
        // Champs propres aux clients
        TypeProfil typeProfil,
        LocalDate dateNaissance,
        String etablissement,
        Boolean mineur,
        // Champ propre au personnel
        Long creeParId
) {
    public static UtilisateurResponse from(Utilisateur u) {
        TypeProfil typeProfil = null;
        LocalDate dateNaissance = null;
        String etablissement = null;
        Boolean mineur = null;
        Long creeParId = null;
        if (u instanceof Client c) {
            typeProfil = c.getTypeProfil();
            dateNaissance = c.getDateNaissance();
            etablissement = c.getEtablissement();
            mineur = c.isMineur();
        } else if (u instanceof Personnel p && p.getCreePar() != null) {
            creeParId = p.getCreePar().getId();
        }
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getTelephone(), u.getRole(), u.isActif(), u.getDateCreation(),
                typeProfil, dateNaissance, etablissement, mineur, creeParId);
    }
}
