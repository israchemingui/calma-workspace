package com.calma.workspace.dto;

/** Jeton JWT renvoyé après une connexion réussie (US1.2). */
public record ConnexionResponse(
        String token,
        String type,
        long expireDansSecondes,
        UtilisateurResponse utilisateur
) {
    public ConnexionResponse(String token, long expireDansSecondes, UtilisateurResponse utilisateur) {
        this(token, "Bearer", expireDansSecondes, utilisateur);
    }
}
