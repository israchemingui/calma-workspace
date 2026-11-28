package com.calma.workspace.exception;

/** Violation d'une règle de gestion (ex. : rôle invalide, auto-désactivation). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
