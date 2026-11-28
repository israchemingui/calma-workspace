package com.calma.workspace.dto;

import java.time.Duration;
import java.time.LocalDateTime;

/** Intervalle de temps [debut, fin[. */
public record Creneau(LocalDateTime debut, LocalDateTime fin) {

    public Duration duree() {
        return Duration.between(debut, fin);
    }

    /** Copie élargie de part et d'autre (utilisée pour le temps de battement). */
    public Creneau elargir(Duration marge) {
        return new Creneau(debut.minus(marge), fin.plus(marge));
    }
}
