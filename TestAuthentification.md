# Postman Test Suite – Authentication (Calma‑Workspace)

This file contains a concise list of Postman requests you can create manually (no large JSON import needed).  Each request includes the **method**, **URL**, **headers**, **body** (if any) and a small **Tests** script that you paste into the **Tests** tab.

---

## 1️⃣ Login – obtain a JWT
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/auth/connexion`
- **Headers:** `Content-Type: application/json`
- **Body (raw JSON):**
```json
{ "email": "gerant@calma.tn", "motDePasse": "Gerant123!" }
```
- **Tests tab:**
```javascript
pm.test("Status is 200", () => pm.response.to.have.status(200));
pm.test("Content‑Type is JSON", () => pm.response.to.have.header("Content-Type", /application\/json/));
const json = pm.response.json();
pm.test("Token field exists", () => pm.expect(json).to.have.property('token'));
pm.test("Token has three parts", () => pm.expect(json.token.split('.')).to.have.lengthOf(3));
pm.environment.set("jwt", json.token);
```
- **What you should see:** All four tests pass and an environment variable `jwt` is created.

---

## 2️⃣ Get My Profile (authenticated)
- **Method:** `GET`
- **URL:** `http://localhost:8080/api/auth/utilisateurs/moi`
- **Headers:** `Authorization: Bearer {{jwt}}`
- **Tests tab:**
```javascript
pm.test("Status is 200", () => pm.response.to.have.status(200));
pm.test("Response is JSON", () => pm.response.to.have.header("Content-Type", /application\/json/));
const profile = pm.response.json();
pm.test("Has id, email, role, nom, prenom", () => pm.expect(profile).to.have.all.keys('id','email','nom','prenom','role'));
pm.test("User id is 1", () => pm.expect(profile.id).to.eql(1));
pm.test("Role is GERANT", () => pm.expect(profile.role).to.eql('GERANT'));
```
- **Expected result:** All tests green and the JSON payload of the `gerant` user is displayed.

---

## 3️⃣ Invalid Login – wrong password
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/auth/connexion`
- **Headers:** `Content-Type: application/json`
- **Body:**
```json
{ "email": "gerant@calma.tn", "motDePasse": "WrongPassword" }
```
- **Tests tab:**
```javascript
pm.test("Status is 401 or 403", () => pm.expect([401,403]).to.include(pm.response.code));
pm.test("No token in body", () => pm.expect(pm.response.text()).to.not.include('token'));
```
- **Result:** The request is rejected; both tests pass.

---

## 4️⃣ Access Profile without a token
- **Method:** `GET`
- **URL:** `http://localhost:8080/api/auth/utilisateurs/moi`
- **Headers:** *none*
- **Tests tab:**
```javascript
pm.test("Status is 401 (unauthenticated)", () => pm.response.to.have.status(401));
```
- **Result:** 401 response and green test.

---

## 5️⃣ Verify the app uses the local MySQL configuration
*(requires the Actuator `env` endpoint – already enabled in the project)*
- **Method:** `GET`
- **URL:** `http://localhost:8080/actuator/env`
- **Headers:** `Authorization: Bearer {{jwt}}`
- **Tests tab:**
```javascript
pm.test("Status 200", () => pm.response.to.have.status(200));
const env = pm.response.json();
const src = env.propertySources.find(p => p.name.includes("application-local.properties"));
pm.test("Found local properties source", () => pm.expect(src).to.not.be.undefined);
const dsUrl = src.properties["spring.datasource.url"].value;
pm.test("Datasource URL points to local MySQL", () => pm.expect(dsUrl).to.match(/jdbc:mysql:\/\/localhost:3306\/calma_workspace/));
```
- **Result:** All tests pass, confirming the datasource URL is the local MySQL one.

---

## 6️⃣ (Optional) Health check – Actuator `health`
- **Method:** `GET`
- **URL:** `http://localhost:8080/actuator/health`
- **Tests tab:**
```javascript
pm.test("Status 200", () => pm.response.to.have.status(200));
pm.test("Application is UP", () => pm.expect(pm.response.json().status).to.eql('UP'));
```
- **Result:** Green tests indicate the Spring Boot app started correctly.

---

### How to push this file to the repository
1. **Make sure you are on the right branch** (the branch you are working on):
```powershell
git checkout feature/CWP-2-AuthentificationUtilisateur
```
2. **Stage the new markdown file**:
```powershell
git add TestAuthentification.md
```
3. **Commit** with a clear message:
```powershell
git commit -m "Add Postman test list for authentication (TestAuthentification.md)"
```
4. **Push** to the remote branch:
```powershell
git push origin feature/CWP-2-AuthentificationUtilisateur
```
   *If you see a warning about multiple remote values, you can safely ignore it – the push will still succeed.*

After the push, the file will appear in GitHub under the branch `feature/CWP-2-AuthentificationUtilisateur`. You can then open a Pull Request if you wish:
```
https://github.com/israchemingui/calma-workspace/pull/new/feature/CWP-2-AuthentificationUtilisateur
``` 
---

That’s all! You now have a file with the test definitions and a simple set of git commands to commit and publish it. Let me know if you need any further help.