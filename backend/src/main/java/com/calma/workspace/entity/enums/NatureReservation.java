package com.calma.workspace.entity.enums;

/**
 * Nature d'une réservation : détermine si elle est individuelle ou de groupe
 * et quels types de salles peuvent l'accueillir (voir {@link TypeSalle}).
 */
public enum NatureReservation {
    REVISION_PERSONNELLE(true),
    TACHE_PERSONNELLE(true),
    REVISION_GROUPE(false),
    REUNION(false),
    FORMATION_GROUPE(false);

    private final boolean individuelle;

    NatureReservation(boolean individuelle) {
        this.individuelle = individuelle;
    }

    /** Individuelle : exactement 1 personne. Sinon : au moins 2 personnes. */
    public boolean isIndividuelle() {
        return individuelle;
    }
}
