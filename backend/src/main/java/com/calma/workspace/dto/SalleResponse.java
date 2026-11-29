package com.calma.workspace.dto;

import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.TypeSalle;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public record SalleResponse(
        Long id,
        String nom,
        String description,
        TypeSalle type,
        int capacite,
        boolean active,
        List<EquipementResponse> equipements,
        Set<NatureReservation> naturesAcceptees
) {
    public static SalleResponse from(Salle s) {
        List<EquipementResponse> equipements = s.getEquipements().stream()
                .map(EquipementResponse::from)
                .sorted(Comparator.comparing(EquipementResponse::nom))
                .toList();
        return new SalleResponse(s.getId(), s.getNom(), s.getDescription(), s.getType(),
                s.getCapacite(), s.isActive(), equipements, s.getType().getNaturesAcceptees());
    }
}
