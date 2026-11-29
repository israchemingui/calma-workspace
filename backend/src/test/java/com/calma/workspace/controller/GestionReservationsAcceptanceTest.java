package com.calma.workspace.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'acceptation : gestion des réservations (US3.1, US3.2, US3.3).
 * Règles par défaut : ouverture 08:00-22:00, battement 15 min, pas de 30 min, durée 1 h à 8 h.
 */
class GestionReservationsAcceptanceTest extends AcceptanceTestSupport {

    private final String date = LocalDate.now().plusDays(7).toString();

    // ---------- US3.2 : réserver ----------

    @Test
    void us32_reservationIndividuelleALHeure() throws Exception {
        long box = salle("Box A", "BOX_INDIVIDUEL", 1);
        reserver(nouveauClient("solo@mail.tn"), box, "REVISION_PERSONNELLE", "HEURE", "09:00", "11:00", 1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salleNom").value("Box A"))
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"))
                .andExpect(jsonPath("$.debut", startsWith(date + "T09:00")))
                .andExpect(jsonPath("$.fin", startsWith(date + "T11:00")))
                .andExpect(jsonPath("$.modifiable").value(true));
    }

    @Test
    void us32_reservationDeGroupeALaJournee() throws Exception {
        long salle = salle("Salle Formation", "SALLE_FORMATION", 20);
        reserver(nouveauClient("formateur@mail.tn"), salle, "FORMATION_GROUPE", "JOURNEE", null, null, 15)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.debut", startsWith(date + "T08:00")))
                .andExpect(jsonPath("$.fin", startsWith(date + "T22:00")));
    }

    @Test
    void us32_chevauchementRefuse_409() throws Exception {
        long salle = salle("Salle Réunion", "SALLE_REUNION", 8);
        reserver(nouveauClient("a@mail.tn"), salle, "REUNION", "HEURE", "10:00", "12:00", 4)
                .andExpect(status().isCreated());
        reserver(nouveauClient("b@mail.tn"), salle, "REUNION", "HEURE", "11:00", "13:00", 4)
                .andExpect(status().isConflict());
    }

    @Test
    void us32_tempsDeBattementRespecte() throws Exception {
        long salle = salle("Salle Battement", "SALLE_REUNION", 8);
        reserver(nouveauClient("c@mail.tn"), salle, "REUNION", "HEURE", "10:00", "12:00", 4)
                .andExpect(status().isCreated());
        String autre = nouveauClient("d@mail.tn");
        // 12:00 : pas de battement de 15 min -> refusé
        reserver(autre, salle, "REUNION", "HEURE", "12:00", "13:00", 4)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("battement")));
        // 12:30 : battement respecté -> accepté
        reserver(autre, salle, "REUNION", "HEURE", "12:30", "13:30", 4)
                .andExpect(status().isCreated());
    }

    @Test
    void us32_capaciteDepassee_400() throws Exception {
        long salle = salle("Petite salle", "SALLE_REVISION", 4);
        reserver(nouveauClient("groupe@mail.tn"), salle, "REVISION_GROUPE", "HEURE", "14:00", "16:00", 6)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("maximum 4")));
    }

    @Test
    void us32_natureIncompatibleAvecLaSalle_400() throws Exception {
        long box = salle("Box B", "BOX_INDIVIDUEL", 1);
        reserver(nouveauClient("e@mail.tn"), box, "REUNION", "HEURE", "10:00", "11:00", 1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("n'accepte pas")));
    }

    @Test
    void us32_dureeMaximaleDepassee_400() throws Exception {
        long box = salle("Box C", "BOX_INDIVIDUEL", 1);
        reserver(nouveauClient("f@mail.tn"), box, "TACHE_PERSONNELLE", "HEURE", "08:00", "17:00", 1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("maximale")));
    }

    @Test
    void us32_unClientNePeutPasReserverDeuxSallesEnMemeTemps_409() throws Exception {
        long box1 = salle("Box D", "BOX_INDIVIDUEL", 1);
        long box2 = salle("Box E", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("ubiquite@mail.tn");
        reserver(client, box1, "REVISION_PERSONNELLE", "HEURE", "10:00", "12:00", 1).andExpect(status().isCreated());
        reserver(client, box2, "REVISION_PERSONNELLE", "HEURE", "11:00", "13:00", 1).andExpect(status().isConflict());
    }

    @Test
    void us32_lePersonnelNePeutPasReserver_403() throws Exception {
        long box = salle("Box F", "BOX_INDIVIDUEL", 1);
        reserver(tokenGerant(), box, "REVISION_PERSONNELLE", "HEURE", "10:00", "11:00", 1)
                .andExpect(status().isForbidden());
    }

    // ---------- US3.1 : consulter les disponibilités ----------

    @Test
    void us31_rechercheDesSallesDisponibles() throws Exception {
        long prise = salle("Réunion Prise", "SALLE_REUNION", 10);
        salle("Réunion Libre", "SALLE_REUNION", 10);
        salle("Réunion Petite", "SALLE_REUNION", 3);
        String client = nouveauClient("cherche@mail.tn");
        reserver(client, prise, "REUNION", "HEURE", "10:00", "12:00", 5).andExpect(status().isCreated());

        mvc.perform(get("/api/salles/disponibles")
                        .param("date", date).param("heureDebut", "11:00").param("heureFin", "13:00")
                        .param("nombrePersonnes", "5").param("nature", "REUNION")
                        .header("Authorization", bearer(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", hasItem("Réunion Libre")))
                .andExpect(jsonPath("$[*].nom", not(hasItem("Réunion Prise"))))
                .andExpect(jsonPath("$[*].nom", not(hasItem("Réunion Petite"))));
    }

    @Test
    void us31_planningDUneSalleAvecCreneauxLibres() throws Exception {
        long salle = salle("Salle Planning", "SALLE_REUNION", 8);
        String client = nouveauClient("planning@mail.tn");
        reserver(client, salle, "REUNION", "HEURE", "10:00", "12:00", 4).andExpect(status().isCreated());

        mvc.perform(get("/api/salles/" + salle + "/planning").param("date", date)
                        .header("Authorization", bearer(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.occupes", hasSize(1)))
                .andExpect(jsonPath("$.libres", hasSize(2)))
                // battement 15 min + pas 30 min : libre jusqu'à 09:30, puis à partir de 12:30
                .andExpect(jsonPath("$.libres[0].debut", startsWith(date + "T08:00")))
                .andExpect(jsonPath("$.libres[0].fin", startsWith(date + "T09:30")))
                .andExpect(jsonPath("$.libres[1].debut", startsWith(date + "T12:30")))
                .andExpect(jsonPath("$.libres[1].fin", startsWith(date + "T22:00")));
    }

    // ---------- US3.3 : modifier et consulter l'historique ----------

    @Test
    void us33_modificationDeSaReservation() throws Exception {
        long salle = salle("Salle Modif", "SALLE_REUNION", 8);
        String client = nouveauClient("modif@mail.tn");
        long id = id(reserver(client, salle, "REUNION", "HEURE", "10:00", "12:00", 4)
                .andExpect(status().isCreated()));

        // Décaler d'une heure : ne doit pas entrer en conflit avec elle-même
        mvc.perform(put("/api/reservations/" + id).header("Authorization", bearer(client))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(salle, "REUNION", "HEURE", "11:00", "13:00", 6)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.debut", startsWith(date + "T11:00")))
                .andExpect(jsonPath("$.nombrePersonnes").value(6));
    }

    @Test
    void us33_unClientNePeutPasModifierLaReservationDUnAutre_404() throws Exception {
        long salle = salle("Salle Privée", "SALLE_REUNION", 8);
        long id = id(reserver(nouveauClient("proprio@mail.tn"), salle, "REUNION", "HEURE", "10:00", "12:00", 4));
        mvc.perform(put("/api/reservations/" + id).header("Authorization", bearer(nouveauClient("autre@mail.tn")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps(salle, "REUNION", "HEURE", "14:00", "15:00", 4)))
                .andExpect(status().isNotFound());
    }

    @Test
    void us33_historiqueDuPlusRecentAuPlusAncien() throws Exception {
        long box = salle("Box Historique", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("histo@mail.tn");
        reserver(client, box, "TACHE_PERSONNELLE", "HEURE", "09:00", "10:00", 1).andExpect(status().isCreated());
        reserver(client, box, "TACHE_PERSONNELLE", "HEURE", "15:00", "16:00", 1).andExpect(status().isCreated());
        nouveauClient("intrus.histo@mail.tn");

        mvc.perform(get("/api/reservations/mes-reservations").header("Authorization", bearer(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].debut", startsWith(date + "T15:00")))
                .andExpect(jsonPath("$[1].debut", startsWith(date + "T09:00")));
    }

    @Test
    void annulationLibereLeCreneau() throws Exception {
        long salle = salle("Salle Annulation", "SALLE_REUNION", 8);
        String client = nouveauClient("annule@mail.tn");
        long id = id(reserver(client, salle, "REUNION", "HEURE", "10:00", "12:00", 4));

        mvc.perform(patch("/api/reservations/" + id + "/annulation").header("Authorization", bearer(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ANNULEE"))
                .andExpect(jsonPath("$.modifiable").value(false));

        reserver(nouveauClient("suivant@mail.tn"), salle, "REUNION", "HEURE", "10:00", "12:00", 4)
                .andExpect(status().isCreated());
    }

    // ---------- utilitaires ----------

    private ResultActions reserver(String token, long salleId, String nature, String mode,
                                   String heureDebut, String heureFin, int personnes) throws Exception {
        return mvc.perform(post("/api/reservations").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(corps(salleId, nature, mode, heureDebut, heureFin, personnes)));
    }

    private String corps(long salleId, String nature, String mode, String heureDebut, String heureFin,
                         int personnes) {
        return """
                {"salleId":%d,"nature":"%s","mode":"%s","date":"%s",
                 "heureDebut":%s,"heureFin":%s,"nombrePersonnes":%d}"""
                .formatted(salleId, nature, mode, date, json(heureDebut), json(heureFin), personnes);
    }

    private static String json(String valeur) {
        return valeur == null ? "null" : "\"" + valeur + "\"";
    }
}
