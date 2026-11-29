package com.calma.workspace.exception;

/** Conflit avec l'état actuel des données (créneau déjà pris, nom déjà utilisé...) : HTTP 409. */
public class ConflitException extends RuntimeException {
    public ConflitException(String message) {
        super(message);
    }
}
