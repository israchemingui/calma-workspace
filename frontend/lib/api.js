import { clearSession, getSession } from "./session";

/** Erreur renvoyée par l'API, avec un message lisible en français. */
export class ApiError extends Error {
  constructor(status, message, fields) {
    super(message);
    this.status = status;
    this.fields = fields;
  }
}

const DEFAULT_MESSAGES = {
  401: "Session expirée ou identifiants invalides. Reconnectez-vous.",
  403: "Vous n'avez pas les droits pour cette action.",
  404: "Élément introuvable.",
};

/**
 * Appelle le backend Spring Boot. Les URL /api/* sont relayées vers lui par Next.js
 * (voir next.config.mjs). Le jeton de la session est ajouté automatiquement.
 */
export async function api(path, { method = "GET", body, auth = true } = {}) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const session = auth ? getSession() : null;
  if (session) headers.Authorization = `Bearer ${session.token}`;

  let res;
  try {
    res = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch {
    throw new ApiError(0, "Impossible de joindre le serveur.");
  }

  if (res.status === 204) return null;
  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }

  if (!res.ok) {
    if (res.status >= 500 && !data) {
      throw new ApiError(res.status, "Le backend ne répond pas. Lancez-le avec « ./mvnw spring-boot:run » dans le dossier backend.");
    }
    if (res.status === 401 && session) clearSession();
    let message = data?.detail || DEFAULT_MESSAGES[res.status] || `Erreur ${res.status}`;
    if (data?.erreurs) {
      message += " : " + Object.entries(data.erreurs).map(([champ, msg]) => `${champ} ${msg}`).join(", ");
    }
    throw new ApiError(res.status, message, data?.erreurs);
  }
  return data;
}
