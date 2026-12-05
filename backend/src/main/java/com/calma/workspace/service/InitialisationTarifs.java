package com.calma.workspace.service;

import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Tarif;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.TarifRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Au démarrage :
 * - crée un tarif par défaut pour chaque type de salle qui n'en a pas (modifiable ensuite par le gérant) ;
 * - calcule le montant des réservations créées avant le Sprint 3 (colonne montant vide).
 */
@Component
@RequiredArgsConstructor
public class InitialisationTarifs implements ApplicationRunner {

    /** Tarifs par défaut en dinars : {horaire, journalier}. */
    private static final Map<TypeSalle, String[]> TARIFS_PAR_DEFAUT = Map.of(
            TypeSalle.BOX_INDIVIDUEL, new String[]{"4", "25"},
            TypeSalle.SALLE_REVISION, new String[]{"10", "60"},
            TypeSalle.SALLE_REUNION, new String[]{"15", "90"},
            TypeSalle.SALLE_FORMATION, new String[]{"25", "150"});

    private final TarifRepository tarifRepository;
    private final ReservationRepository reservationRepository;
    private final TarificationService tarification;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        TARIFS_PAR_DEFAUT.forEach((type, valeurs) -> {
            if (tarifRepository.findByTypeSalle(type).isEmpty()) {
                tarifRepository.save(new Tarif(type, new BigDecimal(valeurs[0]), new BigDecimal(valeurs[1])));
            }
        });
        for (Reservation r : reservationRepository.findByMontantIsNull()) {
            r.setMontant(tarification.calculerPrix(r.getSalle().getType(), r.getMode(), r.getDebut(), r.getFin()));
        }
    }
}
