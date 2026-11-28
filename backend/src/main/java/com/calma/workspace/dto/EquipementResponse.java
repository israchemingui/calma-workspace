package com.calma.workspace.dto;

import com.calma.workspace.entity.Equipement;

public record EquipementResponse(Long id, String nom) {

    public static EquipementResponse from(Equipement e) {
        return new EquipementResponse(e.getId(), e.getNom());
    }
}
