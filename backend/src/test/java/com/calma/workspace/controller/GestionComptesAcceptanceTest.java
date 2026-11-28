package com.calma.workspace.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests d'acceptation du Sprint 1 : gestion des comptes (US1.1, US1.2, US1.3). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GestionComptesAcceptanceTest {

    private static final String GERANT_EMAIL = "gerant@calma.tn";
    private static final String GERANT_MDP = "Gerant123!";

    @Autowired
    MockMvc mvc;

    // ---------- US1.1 : créer un compte ----------

    @Test
    void us11_inscriptionReussie_neRenvoiePasLeMotDePasse() throws Exception {
        inscrire("Sara.Client@Mail.tn", "MotDePasse1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("sara.client@mail.tn"))
                .andExpect(jsonPath("$.role").value("CLIENT"))
                .andExpect(jsonPath("$.typeProfil").value("ETUDIANT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void us11_emailDejaUtilise_409() throws Exception {
        inscrire("double@mail.tn", "MotDePasse1").andExpect(status().isCreated());
        inscrire("DOUBLE@mail.tn", "MotDePasse1").andExpect(status().isConflict());
    }

    @Test
    void us11_donneesInvalides_400() throws Exception {
        inscrire("pas-un-email", "court")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.email").exists())
                .andExpect(jsonPath("$.erreurs.motDePasse").exists());
    }

    // ---------- US1.2 : se connecter ----------

    @Test
    void us12_connexionPuisAccesEspacePersonnel() throws Exception {
        inscrire("ali@mail.tn", "MotDePasse1").andExpect(status().isCreated());
        String token = connecter("ali@mail.tn", "MotDePasse1");

        mvc.perform(get("/api/utilisateurs/moi").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ali@mail.tn"));
    }

    @Test
    void us12_mauvaisMotDePasse_401() throws Exception {
        inscrire("bob@mail.tn", "MotDePasse1").andExpect(status().isCreated());
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("bob@mail.tn", "Mauvais123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void us12_espacePersonnelSansJeton_401() throws Exception {
        mvc.perform(get("/api/utilisateurs/moi")).andExpect(status().isUnauthorized());
    }

    // ---------- US1.3 : le gérant crée les agents ----------

    @Test
    void us13_gerantCreeUnAgentQuiPeutSeConnecter() throws Exception {
        String tokenGerant = connecter(GERANT_EMAIL, GERANT_MDP);

        creerAgent(tokenGerant, "agent.paiement@calma.tn", "AGENT_PAIEMENT")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("AGENT_PAIEMENT"))
                .andExpect(jsonPath("$.creeParId").isNumber());

        String tokenAgent = connecter("agent.paiement@calma.tn", "AgentMdp123");
        mvc.perform(get("/api/utilisateurs/moi").header("Authorization", "Bearer " + tokenAgent))
                .andExpect(jsonPath("$.role").value("AGENT_PAIEMENT"));
    }

    @Test
    void us13_roleClientRefusePourLePersonnel_400() throws Exception {
        creerAgent(connecter(GERANT_EMAIL, GERANT_MDP), "x@calma.tn", "CLIENT")
                .andExpect(status().isBadRequest());
    }

    @Test
    void us13_unClientNePeutPasCreerDAgent_403() throws Exception {
        inscrire("intrus@mail.tn", "MotDePasse1");
        creerAgent(connecter("intrus@mail.tn", "MotDePasse1"), "y@calma.tn", "AGENT_SUIVI")
                .andExpect(status().isForbidden());
    }

    @Test
    void us13_changementDeRolePuisDesactivation() throws Exception {
        String tokenGerant = connecter(GERANT_EMAIL, GERANT_MDP);
        String reponse = creerAgent(tokenGerant, "suivi@calma.tn", "AGENT_SUIVI")
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(reponse, "$.id");

        mvc.perform(patch("/api/personnel/" + id + "/role").header("Authorization", "Bearer " + tokenGerant)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"AGENT_PAIEMENT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("AGENT_PAIEMENT"));

        mvc.perform(patch("/api/personnel/" + id + "/statut").header("Authorization", "Bearer " + tokenGerant)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actif\":false}"))
                .andExpect(jsonPath("$.actif").value(false));

        // Un compte désactivé ne peut plus se connecter
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("suivi@calma.tn", "AgentMdp123")))
                .andExpect(status().isForbidden());
    }

    // ---------- utilitaires ----------

    private org.springframework.test.web.servlet.ResultActions inscrire(String email, String mdp) throws Exception {
        String body = """
                {"nom":"Test","prenom":"Client","email":"%s","motDePasse":"%s",
                 "typeProfil":"ETUDIANT","dateNaissance":"2003-05-10"}""".formatted(email, mdp);
        return mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private org.springframework.test.web.servlet.ResultActions creerAgent(String token, String email, String role)
            throws Exception {
        String body = """
                {"nom":"Agent","prenom":"Test","email":"%s","motDePasse":"AgentMdp123","role":"%s"}"""
                .formatted(email, role);
        return mvc.perform(post("/api/personnel").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String connecter(String email, String mdp) throws Exception {
        String reponse = mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json(email, mdp)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.token");
    }

    private static String json(String email, String mdp) {
        return "{\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email, mdp);
    }
}
