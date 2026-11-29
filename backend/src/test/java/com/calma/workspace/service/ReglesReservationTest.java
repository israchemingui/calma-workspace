package com.calma.workspace.service;

import com.calma.workspace.config.ReservationProperties;
import com.calma.workspace.dto.Creneau;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.exception.RegleMetierException;
import org.junit.jupiter.api.Test;

import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tests unitaires des règles de réservation, avec une horloge fixée au 01/12/2026 à 09:10. */
class ReglesReservationTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEMAIN = AUJOURDHUI.plusDays(1);

    private final ReglesReservation regles = new ReglesReservation(
            new ReservationProperties(LocalTime.of(8, 0), LocalTime.of(22, 0), Duration.ofHours(1),
                    Duration.ofHours(8), Duration.ofMinutes(15), Duration.ofMinutes(30), Duration.ofHours(2)),
            Clock.fixed(AUJOURDHUI.atTime(9, 10).atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault()));

    private Creneau heure(LocalDate date, int hDebut, int mDebut, int hFin, int mFin) {
        return regles.calculerCreneau(ModeReservation.HEURE, date,
                LocalTime.of(hDebut, mDebut), LocalTime.of(hFin, mFin));
    }

    @Test
    void creneauHoraireValide() {
        Creneau c = heure(DEMAIN, 10, 0, 12, 30);
        assertThat(c.debut()).isEqualTo(DEMAIN.atTime(10, 0));
        assertThat(c.fin()).isEqualTo(DEMAIN.atTime(12, 30));
    }

    @Test
    void journeeCouvreLesHorairesDOuverture() {
        Creneau c = regles.calculerCreneau(ModeReservation.JOURNEE, DEMAIN, null, null);
        assertThat(c.debut()).isEqualTo(DEMAIN.atTime(8, 0));
        assertThat(c.fin()).isEqualTo(DEMAIN.atTime(22, 0));
    }

    @Test
    void refuseHorsHorairesDOuverture() {
        assertThatThrownBy(() -> heure(DEMAIN, 7, 0, 9, 0)).hasMessageContaining("ouvert");
        assertThatThrownBy(() -> heure(DEMAIN, 21, 0, 23, 0)).hasMessageContaining("ouvert");
    }

    @Test
    void refuseDureeTropCourteOuTropLongue() {
        assertThatThrownBy(() -> heure(DEMAIN, 10, 0, 10, 30)).hasMessageContaining("minimale");
        assertThatThrownBy(() -> heure(DEMAIN, 8, 0, 16, 30)).hasMessageContaining("maximale");
    }

    @Test
    void refuseHorairesNonAlignes() {
        assertThatThrownBy(() -> heure(DEMAIN, 10, 15, 12, 0)).hasMessageContaining("multiples de 30");
    }

    @Test
    void refuseFinAvantDebut() {
        assertThatThrownBy(() -> heure(DEMAIN, 12, 0, 10, 0)).hasMessageContaining("après");
    }

    @Test
    void refuseLePasseEtLeCreneauDejaCommence() {
        assertThatThrownBy(() -> heure(AUJOURDHUI.minusDays(1), 10, 0, 12, 0)).hasMessageContaining("passé");
        assertThatThrownBy(() -> heure(AUJOURDHUI, 9, 0, 11, 0)).hasMessageContaining("passé");
        assertThatThrownBy(() -> regles.calculerCreneau(ModeReservation.JOURNEE, AUJOURDHUI, null, null))
                .hasMessageContaining("passé");
        assertThat(heure(AUJOURDHUI, 10, 0, 11, 0)).isNotNull();
    }

    @Test
    void compatibiliteSalleNatureEtNombreDePersonnes() {
        Salle box = new Salle("Box 1", null, TypeSalle.BOX_INDIVIDUEL, 1);
        Salle reunion = new Salle("Réunion A", null, TypeSalle.SALLE_REUNION, 8);

        regles.verifierCompatibilite(box, NatureReservation.REVISION_PERSONNELLE, 1);
        regles.verifierCompatibilite(reunion, NatureReservation.REUNION, 8);

        assertThatThrownBy(() -> regles.verifierCompatibilite(box, NatureReservation.REUNION, 1))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("n'accepte pas");
        assertThatThrownBy(() -> regles.verifierCompatibilite(reunion, NatureReservation.REUNION, 1))
                .hasMessageContaining("au moins 2");
        assertThatThrownBy(() -> regles.verifierCompatibilite(reunion, NatureReservation.REUNION, 9))
                .hasMessageContaining("maximum 8");

        reunion.setActive(false);
        assertThatThrownBy(() -> regles.verifierCompatibilite(reunion, NatureReservation.REUNION, 4))
                .hasMessageContaining("pas disponible");
    }

    @Test
    void arrondisAuPasDe30Minutes() {
        assertThat(regles.arrondirSup(DEMAIN.atTime(10, 15))).isEqualTo(DEMAIN.atTime(10, 30));
        assertThat(regles.arrondirSup(DEMAIN.atTime(10, 30))).isEqualTo(DEMAIN.atTime(10, 30));
        assertThat(regles.arrondirSup(DEMAIN.atTime(10, 30, 5))).isEqualTo(DEMAIN.atTime(11, 0));
        assertThat(regles.arrondirInf(DEMAIN.atTime(9, 45))).isEqualTo(DEMAIN.atTime(9, 30));
    }
}
