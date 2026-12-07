package com.calma.workspace.controller;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Outils communs aux tests d'acceptation : chaque test est annulé (rollback) à la fin. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class AcceptanceTestSupport {

    protected static final String GERANT_EMAIL = "gerant@calma.tn";
    protected static final String GERANT_MDP = "Gerant123!";

    @Autowired
    protected MockMvc mvc;

    protected String tokenGerant() throws Exception {
        return connecter(GERANT_EMAIL, GERANT_MDP);
    }

    /** Inscrit un client puis renvoie son jeton. */
    protected String nouveauClient(String email) throws Exception {
        String body = """
                {"nom":"Test","prenom":"Client","email":"%s","motDePasse":"MotDePasse1",
                 "typeProfil":"ETUDIANT","dateNaissance":"2003-05-10"}""".formatted(email);
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        return connecter(email, "MotDePasse1");
    }

    protected String connecter(String email, String mdp) throws Exception {
        String reponse = mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email, mdp)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.token");
    }

    protected ResultActions creerSalle(String token, String nom, String type, int capacite) throws Exception {
        String body = """
                {"nom":"%s","description":"Salle de test","type":"%s","capacite":%d}"""
                .formatted(nom, type, capacite);
        return mvc.perform(post("/api/salles").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** Crée une salle en tant que gérant et renvoie son identifiant. */
    protected long salle(String nom, String type, int capacite) throws Exception {
        String reponse = creerSalle(tokenGerant(), nom, type, capacite)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(reponse, "$.id")).longValue();
    }

    /** Le gérant crée un compte agent (AGENT_SUIVI, AGENT_PAIEMENT...) ; renvoie le jeton de l'agent. */
    protected String nouvelAgent(String email, String role) throws Exception {
        String body = """
                {"nom":"Agent","prenom":"Test","email":"%s","motDePasse":"MotDePasse1","role":"%s"}"""
                .formatted(email, role);
        mvc.perform(post("/api/personnel").header("Authorization", bearer(tokenGerant()))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        return connecter(email, "MotDePasse1");
    }

    /** Réservation par un client ; heureDebut / heureFin à null pour une réservation à la journée. */
    protected ResultActions reserver(String token, long salleId, String nature, String mode, String date,
                                     String heureDebut, String heureFin, int personnes) throws Exception {
        String body = """
                {"salleId":%d,"nature":"%s","mode":"%s","date":"%s",
                 "heureDebut":%s,"heureFin":%s,"nombrePersonnes":%d}"""
                .formatted(salleId, nature, mode, date, texteJson(heureDebut), texteJson(heureFin), personnes);
        return mvc.perform(post("/api/reservations").header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String texteJson(String valeur) {
        return valeur == null ? "null" : "\"" + valeur + "\"";
    }

    protected static long id(ResultActions resultat) throws Exception {
        return ((Number) JsonPath.read(resultat.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}
