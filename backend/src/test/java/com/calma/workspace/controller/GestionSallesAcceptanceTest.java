package com.calma.workspace.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests d'acceptation : gestion des salles (US2.1, US2.2, US2.3). */
class GestionSallesAcceptanceTest extends AcceptanceTestSupport {

    // ---------- US2.2 / US2.3 : le gérant configure les salles ----------

    @Test
    void us22_us23_gerantCreeUneSalleAvecCapaciteEtEquipements() throws Exception {
        String token = tokenGerant();
        String equipements = mvc.perform(get("/api/equipements").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(equipements, "$[0:2].id");

        String body = """
                {"nom":"Salle Atlas","description":"Grande salle lumineuse","type":"SALLE_REUNION",
                 "capacite":10,"equipementIds":[%d,%d]}""".formatted(ids.get(0), ids.get(1));
        mvc.perform(post("/api/salles").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Salle Atlas"))
                .andExpect(jsonPath("$.capacite").value(10))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.equipements", hasSize(2)))
                .andExpect(jsonPath("$.naturesAcceptees", hasItem("REUNION")));
    }

    @Test
    void us22_gerantModifieUneSalle() throws Exception {
        long id = salle("Salle Carthage", "SALLE_REVISION", 6);
        mvc.perform(put("/api/salles/" + id).header("Authorization", bearer(tokenGerant()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Salle Carthage 2\",\"type\":\"SALLE_REVISION\",\"capacite\":12}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Salle Carthage 2"))
                .andExpect(jsonPath("$.capacite").value(12));
    }

    @Test
    void us22_nomDejaUtilise_409() throws Exception {
        salle("Salle Unique", "SALLE_REUNION", 6);
        creerSalle(tokenGerant(), "salle unique", "SALLE_REUNION", 4).andExpect(status().isConflict());
    }

    @Test
    void us23_capaciteIncoherenteAvecLeType_400() throws Exception {
        creerSalle(tokenGerant(), "Box trop grand", "BOX_INDIVIDUEL", 3)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("entre 1 et 1")));
    }

    @Test
    void us22_unClientNePeutPasCreerDeSalle_403() throws Exception {
        creerSalle(nouveauClient("client.salle@mail.tn"), "Pirate", "SALLE_REUNION", 4)
                .andExpect(status().isForbidden());
    }

    @Test
    void us22_salleDesactiveeInvisiblePourLesClients() throws Exception {
        long id = salle("Salle Fermée", "SALLE_REUNION", 6);
        mvc.perform(patch("/api/salles/" + id + "/statut").header("Authorization", bearer(tokenGerant()))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actif\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        String client = nouveauClient("curieux@mail.tn");
        mvc.perform(get("/api/salles").header("Authorization", bearer(client)))
                .andExpect(jsonPath("$[*].nom", not(hasItem("Salle Fermée"))));
        mvc.perform(get("/api/salles/" + id).header("Authorization", bearer(client)))
                .andExpect(status().isNotFound());
        // Le gérant la voit toujours
        mvc.perform(get("/api/salles?inclureInactives=true").header("Authorization", bearer(tokenGerant())))
                .andExpect(jsonPath("$[*].nom", hasItem("Salle Fermée")));
    }

    @Test
    void us22_suppressionDUneSalleJamaisReservee_204() throws Exception {
        long id = salle("Salle Éphémère", "SALLE_REUNION", 6);
        mvc.perform(delete("/api/salles/" + id).header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isNoContent());
    }

    @Test
    void us22_salleDejaReservee_nePeutEtreNiSupprimeeNiDesactivee_409() throws Exception {
        long id = salle("Salle Occupée", "SALLE_REUNION", 6);
        String client = nouveauClient("reserveur@mail.tn");
        String date = LocalDate.now().plusDays(5).toString();
        mvc.perform(post("/api/reservations").header("Authorization", bearer(client))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"salleId":%d,"nature":"REUNION","mode":"HEURE","date":"%s",
                                 "heureDebut":"10:00","heureFin":"12:00","nombrePersonnes":4}"""
                                .formatted(id, date)))
                .andExpect(status().isCreated());

        String gerant = tokenGerant();
        mvc.perform(delete("/api/salles/" + id).header("Authorization", bearer(gerant)))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/salles/" + id + "/statut").header("Authorization", bearer(gerant))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actif\":false}"))
                .andExpect(status().isConflict());
        // Réduire la capacité sous le nombre de personnes déjà réservé est refusé
        mvc.perform(put("/api/salles/" + id).header("Authorization", bearer(gerant))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Salle Occupée\",\"type\":\"SALLE_REUNION\",\"capacite\":3}"))
                .andExpect(status().isConflict());
    }

    // ---------- US2.1 : consulter les salles ----------

    @Test
    void us21_clientConsulteLesSallesAvecFiltres() throws Exception {
        salle("Box Zen", "BOX_INDIVIDUEL", 1);
        salle("Salle Formation Pro", "SALLE_FORMATION", 25);
        String client = nouveauClient("visiteur@mail.tn");

        mvc.perform(get("/api/salles").header("Authorization", bearer(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", hasItems("Box Zen", "Salle Formation Pro")));
        mvc.perform(get("/api/salles?capaciteMin=20").header("Authorization", bearer(client)))
                .andExpect(jsonPath("$[*].nom", hasItem("Salle Formation Pro")))
                .andExpect(jsonPath("$[*].nom", not(hasItem("Box Zen"))));
        mvc.perform(get("/api/salles?type=BOX_INDIVIDUEL").header("Authorization", bearer(client)))
                .andExpect(jsonPath("$[*].type", everyItem(is("BOX_INDIVIDUEL"))));
    }

    @Test
    void us21_consultationSansConnexion_401() throws Exception {
        mvc.perform(get("/api/salles")).andExpect(status().isUnauthorized());
    }
}
