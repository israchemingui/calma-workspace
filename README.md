# Calma Workspace - Gestion d'Espaces de Travail

Projet réalisé dans le cadre du module **Méthodes Agiles (Scrum)** - D-IINFO 2026-2027.

---

## 👥 Équipe & Rôles Scrum (Sprint 1)

* **CWP-1 / US1.1** : Inscription client
* **CWP-2 / US1.2** : Connexion & authentification JWT
* **CWP-3 / US1.3** : **Gestion des comptes agents et attribution des rôles par le gérant** *(Responsable : Eya Kilani)*

---

## 🛠️ Stack Technique

* **Framework** : Spring Boot 4.2.0 (Java 21)
* **Sécurité** : Spring Security & JWT (OAuth2 Resource Server, Nimbus Jose JWT)
* **Persistance** : Spring Data JPA, Hibernate, base H2 en mémoire (compatible MySQL)
* **Validation** : Jakarta Validation
* **Tests** : JUnit 5, MockMvc, AssertJ

---

## 📌 Documentation des Endpoints - Ticket CWP-3 (US1.3)

### 1. Création d'un compte agent par le gérant
* **Méthode** : `POST`
* **URL** : `/api/personnel`
* **Sécurité** : Réservé au rôle `ROLE_GERANT` (Bearer Token)
* **Payload (JSON)** :
```json
{
  "nom": "Ben Salah",
  "prenom": "Mohamed",
  "email": "agent.paiement@calma.tn",
  "motDePasse": "Agent123!",
  "telephone": "20123456",
  "role": "AGENT_PAIEMENT"
}
```
* **Codes de statut** : `201 Created`, `400 Bad Request` (données invalides ou rôle client refusé), `403 Forbidden` (non gérant), `409 Conflict` (email déjà utilisé).

### 2. Liste du personnel
* **Méthode** : `GET`
* **URL** : `/api/personnel`
* **Sécurité** : Réservé au rôle `ROLE_GERANT`

### 3. Modification du rôle d'un agent
* **Méthode** : `PATCH`
* **URL** : `/api/personnel/{id}/role`
* **Sécurité** : Réservé au rôle `ROLE_GERANT`
* **Payload (JSON)** :
```json
{
  "role": "AGENT_SUIVI"
}
```

### 4. Activation / Désactivation du statut d'un agent
* **Méthode** : `PATCH`
* **URL** : `/api/personnel/{id}/statut`
* **Sécurité** : Réservé au rôle `ROLE_GERANT`
* **Payload (JSON)** :
```json
{
  "actif": false
}
```

---

## 🧪 Tests d'acceptation (Sprint 1)

Les tests d'acceptation du Sprint 1 se trouvent dans :
`src/test/java/com/calma/workspace/controller/GestionComptesAcceptanceTest.java`

* Validation des inscriptions
* Validation de la connexion JWT et protection des routes
* Tests complets du cycle de vie des agents gérés par le gérant (US1.3)
