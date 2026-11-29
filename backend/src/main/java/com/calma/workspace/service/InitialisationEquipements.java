package com.calma.workspace.service;

import com.calma.workspace.entity.Equipement;
import com.calma.workspace.repository.EquipementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Remplit le catalogue d'équipements au premier démarrage. */
@Component
@RequiredArgsConstructor
public class InitialisationEquipements implements ApplicationRunner {

    private static final List<String> EQUIPEMENTS_PAR_DEFAUT = List.of(
            "Wi-Fi", "Tableau blanc", "Vidéoprojecteur", "Écran TV",
            "Climatisation", "Prises électriques", "Paperboard");

    private final EquipementRepository equipementRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (equipementRepository.count() == 0) {
            EQUIPEMENTS_PAR_DEFAUT.forEach(nom -> equipementRepository.save(new Equipement(nom)));
        }
    }
}
