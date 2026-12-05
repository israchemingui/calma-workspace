/*
 * Session de l'utilisateur connecté (jeton JWT + profil), gardée dans le localStorage.
 * À n'appeler que côté navigateur (gestionnaires d'événements ou composants "browser only").
 */

const KEY = "calma.session";

export function getSession() {
  if (typeof window === "undefined") return null;
  try {
    const session = JSON.parse(localStorage.getItem(KEY));
    if (!session) return null;
    if (session.expiresAt && Date.now() > session.expiresAt) {
      localStorage.removeItem(KEY);
      return null;
    }
    return session;
  } catch {
    return null;
  }
}

/** Enregistre la réponse de POST /api/auth/connexion. */
export function saveSession({ token, expireDansSecondes, utilisateur }) {
  const session = { token, utilisateur, expiresAt: Date.now() + expireDansSecondes * 1000 };
  localStorage.setItem(KEY, JSON.stringify(session));
  return session;
}

export function clearSession() {
  localStorage.removeItem(KEY);
}

/** Page d'accueil après connexion, selon le rôle. */
const ACCUEIL = { GERANT: "/gerant", AGENT_SUIVI: "/suivi", AGENT_PAIEMENT: "/paiement" };

export function homeFor(role) {
  return ACCUEIL[role] ?? "/espace";
}
