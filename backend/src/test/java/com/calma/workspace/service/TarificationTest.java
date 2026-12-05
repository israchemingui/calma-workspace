package com.calma.workspace.service;

import com.calma.workspace.entity.Tarif;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.TypeSalle;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests unitaires du calcul du prix (US4.1) et du taux d'occupation (US5.2). */
class TarificationTest {

    private final Tarif tarif = new Tarif(TypeSalle.SALLE_REUNION, new BigDecimal("12.500"), new BigDecimal("80"));

    @Test
    void prixALHeureProportionnelALaDuree() {
        assertThat(TarificationService.prix(tarif, ModeReservation.HEURE, Duration.ofHours(2)))
                .isEqualByComparingTo("25.000");
    }

    @Test
    void uneDemiHeureComptepourUneDemiHeure() {
        assertThat(TarificationService.prix(tarif, ModeReservation.HEURE, Duration.ofMinutes(90)))
                .isEqualByComparingTo("18.750");
    }

    @Test
    void prixALaJourneeIndependantDeLaDuree() {
        assertThat(TarificationService.prix(tarif, ModeReservation.JOURNEE, Duration.ofHours(14)))
                .isEqualByComparingTo("80.000");
    }

    @Test
    void arrondiAuMillime() {
        Tarif t = new Tarif(TypeSalle.BOX_INDIVIDUEL, new BigDecimal("3.333"), new BigDecimal("20"));
        assertThat(TarificationService.prix(t, ModeReservation.HEURE, Duration.ofMinutes(90)))
                .isEqualByComparingTo("5.000"); // 3,333 × 1,5 = 4,9995 -> 5,000
    }

    @Test
    void tauxDOccupation() {
        assertThat(OccupationService.taux(210, 840)).isEqualTo(25.0);
        assertThat(OccupationService.taux(100, 300)).isEqualTo(33.3);
        assertThat(OccupationService.taux(0, 0)).isZero();
    }
}
