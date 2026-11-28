package com.calma.workspace.service;

import com.calma.workspace.dto.EquipementRequest;
import com.calma.workspace.dto.EquipementResponse;
import com.calma.workspace.entity.Equipement;
import com.calma.workspace.exception.ConflitException;
import com.calma.workspace.repository.EquipementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Catalogue des équipements que le gérant peut attribuer aux salles (US2.3). */
@Service
@RequiredArgsConstructor
public class EquipementService {

    private final EquipementRepository equipementRepository;

    @Transactional(readOnly = true)
    public List<EquipementResponse> lister() {
        return equipementRepository.findAllByOrderByNomAsc().stream()
                .map(EquipementResponse::from)
                .toList();
    }

    @Transactional
    public EquipementResponse creer(EquipementRequest req) {
        String nom = req.nom().trim();
        if (equipementRepository.existsByNomIgnoreCase(nom)) {
            throw new ConflitException("L'équipement « %s » existe déjà".formatted(nom));
        }
        return EquipementResponse.from(equipementRepository.save(new Equipement(nom)));
    }
}
