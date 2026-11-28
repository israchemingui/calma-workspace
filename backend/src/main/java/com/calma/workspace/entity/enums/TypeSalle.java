package com.calma.workspace.entity.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static com.calma.workspace.entity.enums.NatureReservation.*;

/**
 * Types de salles du centre, avec la plage de capacité autorisée
 * et les natures de réservation qu'ils acceptent.
 * Le tarif sera défini par type de salle au Sprint 3 (US4.1).
 */
public enum TypeSalle {
    BOX_INDIVIDUEL(1, 1, EnumSet.of(REVISION_PERSONNELLE, TACHE_PERSONNELLE)),
    SALLE_REVISION(2, 30, EnumSet.of(REVISION_GROUPE)),
    SALLE_REUNION(2, 30, EnumSet.of(REUNION, REVISION_GROUPE)),
    SALLE_FORMATION(2, 100, EnumSet.of(FORMATION_GROUPE, REUNION));

    private final int capaciteMin;
    private final int capaciteMax;
    private final Set<NatureReservation> naturesAcceptees;

    TypeSalle(int capaciteMin, int capaciteMax, Set<NatureReservation> naturesAcceptees) {
        this.capaciteMin = capaciteMin;
        this.capaciteMax = capaciteMax;
        this.naturesAcceptees = Collections.unmodifiableSet(naturesAcceptees);
    }

    public int getCapaciteMin() {
        return capaciteMin;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public Set<NatureReservation> getNaturesAcceptees() {
        return naturesAcceptees;
    }

    public boolean accepte(NatureReservation nature) {
        return naturesAcceptees.contains(nature);
    }
}
