package com.calma.workspace.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests d'acceptation : gestion des tarifs et des paiements (US4.1, US4.2). */
class GestionTarifsPaiementsAcceptanceTest extends AcceptanceTestSupport {

    private final String date = LocalDate.now().plusDays(7).toString();

    // ---------- US4.1 : tarifs ----------

    @Test
    void us41_unTarifParDefautPourChaqueTypeDeSalle() throws Exception {
        mvc.perform(get("/api/tarifs").header("Authorization", bearer(nouveauClient("prix@mail.tn"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].typeSalle",
                        containsInAnyOrder("BOX_INDIVIDUEL", "SALLE_REVISION", "SALLE_REUNION", "SALLE_FORMATION")))
                .andExpect(jsonPath("$[0].tarifHoraire", greaterThan(0.0)));
    }

    @Test
    void us41_leGerantModifieLeTarif_etLePrixEstCalcule() throws Exception {
        modifierTarif(tokenGerant(), "SALLE_REUNION", "12.5", "80")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifHoraire").value(12.5))
                .andExpect(jsonPath("$.tarifJournalier").value(80));

        long salle = salle("Réunion Tarif", "SALLE_REUNION", 8);
        String client = nouveauClient("tarif@mail.tn");
        // 1 h 30 à 12,5 DT/h = 18,750 DT
        reserver(client, salle, "REUNION", "HEURE", date, "10:00", "11:30", 4)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.montant").value(18.75))
                .andExpect(jsonPath("$.payee").value(false));
        // Journée = tarif journalier
        String lendemain = LocalDate.parse(date).plusDays(1).toString();
        reserver(client, salle, "REUNION", "JOURNEE", lendemain, null, null, 4)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.montant").value(80));
    }

    @Test
    void us41_lePrixDUneReservationEstFigeQuandLeTarifChange() throws Exception {
        modifierTarif(tokenGerant(), "BOX_INDIVIDUEL", "5", "30").andExpect(status().isOk());
        long box = salle("Box Tarif", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("fige@mail.tn");
        long reservation = id(reserver(client, box, "REVISION_PERSONNELLE", "HEURE", date, "09:00", "11:00", 1)
                .andExpect(jsonPath("$.montant").value(10)));

        modifierTarif(tokenGerant(), "BOX_INDIVIDUEL", "8", "40").andExpect(status().isOk());

        mvc.perform(get("/api/reservations/" + reservation).header("Authorization", bearer(client)))
                .andExpect(jsonPath("$.montant").value(10));
    }

    @Test
    void us41_tarifsInvalides_400() throws Exception {
        String gerant = tokenGerant();
        modifierTarif(gerant, "SALLE_REVISION", "20", "10")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("journalier")));
        modifierTarif(gerant, "SALLE_REVISION", "0", "10")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.tarifHoraire").exists());
        modifierTarif(gerant, "SALLE_REVISION", "-5", "10").andExpect(status().isBadRequest());
    }

    @Test
    void us41_seulLeGerantModifieLesTarifs_403() throws Exception {
        modifierTarif(nouveauClient("pirate@mail.tn"), "SALLE_REVISION", "1", "2").andExpect(status().isForbidden());
        modifierTarif(nouvelAgent("caisse@calma.tn", "AGENT_PAIEMENT"), "SALLE_REVISION", "1", "2")
                .andExpect(status().isForbidden());
    }

    // ---------- US4.2 : paiements ----------

    @Test
    void us42_rechercherEncaisserEtGenererUnRecu() throws Exception {
        modifierTarif(tokenGerant(), "SALLE_REVISION", "10", "60").andExpect(status().isOk());
        long salle = salle("Révision Caisse", "SALLE_REVISION", 6);
        long reservation = id(reserver(nouveauClient("amine@mail.tn"), salle, "REVISION_GROUPE", "HEURE", date,
                "14:00", "16:00", 3));
        String agent = nouvelAgent("caissier@calma.tn", "AGENT_PAIEMENT");

        // Recherche par email du client : la réservation est à payer
        mvc.perform(get("/api/paiements/reservations").param("q", "amine@").param("filtre", "A_PAYER")
                        .header("Authorization", bearer(agent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) reservation)))
                .andExpect(jsonPath("$[0].montant").value(20))
                .andExpect(jsonPath("$[0].paiement").value(nullValue()));

        // Encaissement : reçu numéroté
        String recu = encaisser(agent, reservation, "ESPECES")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroRecu", matchesPattern("RC-\\d{4}-\\d{6}")))
                .andExpect(jsonPath("$.montant").value(20))
                .andExpect(jsonPath("$.modePaiement").value("ESPECES"))
                .andExpect(jsonPath("$.clientEmail").value("amine@mail.tn"))
                .andExpect(jsonPath("$.salleNom").value("Révision Caisse"))
                .andExpect(jsonPath("$.agent").value("Test Agent"))
                .andReturn().getResponse().getContentAsString();
        long paiementId = ((Number) com.jayway.jsonpath.JsonPath.read(recu, "$.paiementId")).longValue();

        // Le reçu peut être réimprimé
        mvc.perform(get("/api/paiements/" + paiementId + "/recu").header("Authorization", bearer(agent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(reservation));

        // La réservation apparaît comme payée
        mvc.perform(get("/api/paiements/reservations").param("q", String.valueOf(reservation))
                        .header("Authorization", bearer(agent)))
                .andExpect(jsonPath("$[0].paiement.modePaiement").value("ESPECES"));

        // Journal des transactions du jour
        mvc.perform(get("/api/paiements").header("Authorization", bearer(agent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paiements[*].paiementId", hasItem((int) paiementId)))
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(20.0)));
    }

    @Test
    void us42_uneReservationNeSePaiePasDeuxFois_409() throws Exception {
        long box = salle("Box Double", "BOX_INDIVIDUEL", 1);
        long reservation = id(reserver(nouveauClient("double@mail.tn"), box, "TACHE_PERSONNELLE", "HEURE", date,
                "10:00", "11:00", 1));
        String agent = nouvelAgent("caisse2@calma.tn", "AGENT_PAIEMENT");
        encaisser(agent, reservation, "CARTE_BANCAIRE").andExpect(status().isCreated());
        encaisser(agent, reservation, "ESPECES")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("déjà payée")));
    }

    @Test
    void us42_uneReservationAnnuleeNePeutPasEtrePayee_400() throws Exception {
        long box = salle("Box Annulée", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("annule@mail.tn");
        long reservation = id(reserver(client, box, "TACHE_PERSONNELLE", "HEURE", date, "10:00", "11:00", 1));
        mvc.perform(patch("/api/reservations/" + reservation + "/annulation").header("Authorization", bearer(client)))
                .andExpect(status().isOk());
        encaisser(nouvelAgent("caisse3@calma.tn", "AGENT_PAIEMENT"), reservation, "ESPECES")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("annulée")));
    }

    @Test
    void us42_uneReservationPayeeNestPlusModifiableParLeClient() throws Exception {
        long box = salle("Box Payée", "BOX_INDIVIDUEL", 1);
        String client = nouveauClient("paye@mail.tn");
        long reservation = id(reserver(client, box, "TACHE_PERSONNELLE", "HEURE", date, "10:00", "11:00", 1));
        encaisser(nouvelAgent("caisse4@calma.tn", "AGENT_PAIEMENT"), reservation, "CHEQUE")
                .andExpect(status().isCreated());

        mvc.perform(get("/api/reservations/mes-reservations").header("Authorization", bearer(client)))
                .andExpect(jsonPath("$[0].payee").value(true))
                .andExpect(jsonPath("$[0].modifiable").value(false));
        mvc.perform(patch("/api/reservations/" + reservation + "/annulation").header("Authorization", bearer(client)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("déjà payée")));
    }

    @Test
    void us42_reserveALAgentDePaiementEtAuGerant_403() throws Exception {
        String client = nouveauClient("curieux@mail.tn");
        String suivi = nouvelAgent("accueil@calma.tn", "AGENT_SUIVI");
        mvc.perform(get("/api/paiements/reservations").header("Authorization", bearer(client)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/paiements").header("Authorization", bearer(suivi)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/paiements").header("Authorization", bearer(tokenGerant())))
                .andExpect(status().isOk());
    }

    private ResultActions modifierTarif(String token, String type, String horaire, String journalier) throws Exception {
        return mvc.perform(put("/api/tarifs/" + type).header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tarifHoraire\":%s,\"tarifJournalier\":%s}".formatted(horaire, journalier)));
    }

    private ResultActions encaisser(String token, long reservationId, String mode) throws Exception {
        return mvc.perform(post("/api/paiements").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reservationId\":%d,\"modePaiement\":\"%s\"}".formatted(reservationId, mode)));
    }
}
