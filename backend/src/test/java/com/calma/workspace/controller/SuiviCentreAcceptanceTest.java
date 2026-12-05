package com.calma.workspace.controller;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'acceptation : suivi et gestion du centre (US5.1, US5.2).
 * Horaires par défaut : 08:00 - 22:00, soit 14 h d'ouverture par jour.
 */
class SuiviCentreAcceptanceTest extends AcceptanceTestSupport {

    private final LocalDate jour = LocalDate.now().plusDays(7);
    private final String date = jour.toString();

    // ---------- US5.1 : planning quotidien ----------

    @Test
    void us51_planningDuJourSalleParSalle() throws Exception {
        long reunion = salle("Planning Réunion", "SALLE_REUNION", 8);
        long box = salle("Planning Box", "BOX_INDIVIDUEL", 1);
        salle("Planning Vide", "SALLE_REVISION", 6);
        reserver(nouveauClient("sami@mail.tn"), reunion, "REUNION", "HEURE", date, "14:00", "16:00", 5);
        reserver(nouveauClient("lina@mail.tn"), reunion, "REUNION", "HEURE", date, "09:00", "10:00", 3);
        reserver(nouveauClient("omar@mail.tn"), box, "REVISION_PERSONNELLE", "JOURNEE", date, null, null, 1);
        String suivi = nouvelAgent("suivi@calma.tn", "AGENT_SUIVI");

        mvc.perform(get("/api/planning").param("date", date).header("Authorization", bearer(suivi)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value(date))
                .andExpect(jsonPath("$.nombreReservations").value(3))
                .andExpect(jsonPath("$.nombrePersonnes").value(9))
                // Toutes les salles actives, même sans réservation
                .andExpect(jsonPath("$.salles[*].salleNom",
                        hasItems("Planning Réunion", "Planning Box", "Planning Vide")))
                // Réservations triées par heure, avec le client
                .andExpect(jsonPath("$.salles[?(@.salleNom=='Planning Réunion')].reservations[0].clientEmail")
                        .value("lina@mail.tn"))
                .andExpect(jsonPath("$.salles[?(@.salleNom=='Planning Réunion')].reservations[1].debut",
                        hasItem(startsWith(date + "T14:00"))))
                .andExpect(jsonPath("$.salles[?(@.salleNom=='Planning Box')].reservations[0].mode").value("JOURNEE"))
                .andExpect(jsonPath("$.salles[?(@.salleNom=='Planning Vide')].reservations[*]", empty()));
    }

    @Test
    void us51_planningFiltreParSalle() throws Exception {
        long a = salle("Filtre A", "SALLE_REUNION", 8);
        long b = salle("Filtre B", "SALLE_REUNION", 8);
        reserver(nouveauClient("fa@mail.tn"), a, "REUNION", "HEURE", date, "10:00", "11:00", 2);
        reserver(nouveauClient("fb@mail.tn"), b, "REUNION", "HEURE", date, "10:00", "11:00", 2);

        mvc.perform(get("/api/planning").param("date", date).param("salleId", String.valueOf(b))
                        .header("Authorization", bearer(nouvelAgent("suivi2@calma.tn", "AGENT_SUIVI"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salles", hasSize(1)))
                .andExpect(jsonPath("$.salles[0].salleNom").value("Filtre B"))
                .andExpect(jsonPath("$.salles[0].reservations", hasSize(1)))
                .andExpect(jsonPath("$.nombreReservations").value(1));
    }

    @Test
    void us51_lesReservationsAnnuleesSontMasqueesParDefaut() throws Exception {
        long box = salle("Box Annul", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("annul@mail.tn");
        long r = id(reserver(client, box, "TACHE_PERSONNELLE", "HEURE", date, "10:00", "11:00", 1));
        mvc.perform(patch("/api/reservations/" + r + "/annulation").header("Authorization", bearer(client)))
                .andExpect(status().isOk());
        String suivi = nouvelAgent("suivi3@calma.tn", "AGENT_SUIVI");

        mvc.perform(get("/api/planning").param("date", date).param("salleId", String.valueOf(box))
                        .header("Authorization", bearer(suivi)))
                .andExpect(jsonPath("$.salles[0].reservations", empty()));
        mvc.perform(get("/api/planning").param("date", date).param("salleId", String.valueOf(box))
                        .param("inclureAnnulees", "true").header("Authorization", bearer(suivi)))
                .andExpect(jsonPath("$.salles[0].reservations[0].statut").value("ANNULEE"))
                .andExpect(jsonPath("$.nombreReservations").value(0));
    }

    @Test
    void us51_salleInconnue_404() throws Exception {
        mvc.perform(get("/api/planning").param("salleId", "999999").header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isNotFound());
    }

    @Test
    void us51_reserveAuSuiviEtAuGerant_403() throws Exception {
        mvc.perform(get("/api/planning").header("Authorization", bearer(nouveauClient("espion@mail.tn"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/planning").header("Authorization", bearer(nouvelAgent("p@calma.tn", "AGENT_PAIEMENT"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/planning").header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isOk());
    }

    // ---------- US5.2 : occupation des salles ----------

    @Test
    void us52_tauxDOccupationParSalleEtParJour() throws Exception {
        long reunion = salle("Occup Réunion", "SALLE_REUNION", 8);
        salle("Occup Libre", "SALLE_REUNION", 8);
        String client = nouveauClient("occup@mail.tn");
        // Jour 1 : 2 h + 1 h 30 = 3 h 30 sur 14 h -> 25 %
        reserver(client, reunion, "REUNION", "HEURE", date, "09:00", "11:00", 4).andExpect(status().isCreated());
        reserver(client, reunion, "REUNION", "HEURE", date, "14:00", "15:30", 4).andExpect(status().isCreated());
        // Jour 2 : journée complète -> 14 h
        String jour2 = jour.plusDays(1).toString();
        reserver(client, reunion, "REUNION", "JOURNEE", jour2, null, null, 4).andExpect(status().isCreated());

        String salleReunion = "$.salles[?(@.salleNom=='Occup Réunion')].indicateurs";
        mvc.perform(get("/api/occupation").param("debut", date).param("fin", jour2)
                        .header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreJours").value(2))
                .andExpect(jsonPath("$.heuresOuverturesParJour").value(14.0))
                .andExpect(jsonPath(salleReunion + ".nombreReservations").value(3))
                .andExpect(jsonPath(salleReunion + ".heuresReservees").value(17.5))
                .andExpect(jsonPath(salleReunion + ".heuresOuvertes").value(28.0))
                // 17,5 / 28 = 62,5 %
                .andExpect(jsonPath(salleReunion + ".tauxOccupation").value(62.5))
                .andExpect(jsonPath(salleReunion + ".chiffreAffaires", contains(greaterThan(0.0))))
                .andExpect(jsonPath("$.salles[?(@.salleNom=='Occup Libre')].indicateurs.tauxOccupation").value(0.0))
                .andExpect(jsonPath("$.jours", hasSize(2)))
                .andExpect(jsonPath("$.jours[0].heuresReservees").value(3.5))
                .andExpect(jsonPath("$.jours[1].heuresReservees").value(14.0));
    }

    @Test
    void us52_periodeInvalide_400() throws Exception {
        String gerant = tokenGerant();
        mvc.perform(get("/api/occupation").param("debut", date).param("fin", jour.minusDays(1).toString())
                        .header("Authorization", bearer(gerant)))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/occupation").param("debut", date).param("fin", jour.plusDays(400).toString())
                        .header("Authorization", bearer(gerant)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("366")));
    }

    @Test
    void us52_parDefautLesSeptDerniersJours() throws Exception {
        mvc.perform(get("/api/occupation").header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreJours").value(7))
                .andExpect(jsonPath("$.fin").value(LocalDate.now().toString()));
    }

    @Test
    void us52_reserveAuGerant_403() throws Exception {
        mvc.perform(get("/api/occupation").header("Authorization", bearer(nouvelAgent("s@calma.tn", "AGENT_SUIVI"))))
                .andExpect(status().isForbidden());
    }
}
