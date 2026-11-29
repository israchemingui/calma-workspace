/* Libellés français des valeurs renvoyées par le backend, et formatage des dates. */

export const TYPE_SALLE = {
  BOX_INDIVIDUEL: "Box individuel",
  SALLE_REVISION: "Salle de révision",
  SALLE_REUNION: "Salle de réunion",
  SALLE_FORMATION: "Salle de formation",
};

export const NATURE = {
  REVISION_PERSONNELLE: "Révision personnelle",
  TACHE_PERSONNELLE: "Tâche personnelle",
  REVISION_GROUPE: "Révision en groupe",
  REUNION: "Réunion",
  FORMATION_GROUPE: "Formation de groupe",
};

/** Natures individuelles (1 personne) ; les autres demandent au moins 2 personnes. */
export const NATURES_INDIVIDUELLES = ["REVISION_PERSONNELLE", "TACHE_PERSONNELLE"];

export const ROLE = {
  CLIENT: "Client",
  GERANT: "Gérant",
  AGENT_SUIVI: "Agent de suivi",
  AGENT_PAIEMENT: "Agent de paiement",
};

export const TYPE_PROFIL = {
  ETUDIANT: "Étudiant",
  ELEVE_SECONDAIRE: "Élève du secondaire",
  DEVELOPPEUR: "Développeur",
  ENTREPRENEUR: "Entrepreneur",
};

export const STATUT = {
  CONFIRMEE: "Confirmée",
  ANNULEE: "Annulée",
};

const pad = (n) => String(n).padStart(2, "0");

export function todayIso() {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

/** Horaires toutes les 30 minutes de 08:00 à 22:00. */
export const HORAIRES = Array.from({ length: 29 }, (_, i) => `${pad(8 + Math.floor(i / 2))}:${i % 2 ? "30" : "00"}`);

export function formatDate(isoDateTime) {
  return new Date(isoDateTime).toLocaleDateString("fr-FR", { weekday: "long", day: "numeric", month: "long", year: "numeric" });
}

export function formatHeure(isoDateTime) {
  return isoDateTime.slice(11, 16);
}

/** Choisit une nature compatible avec la salle et le nombre de personnes. */
export function natureParDefaut(naturesAcceptees, nombrePersonnes) {
  const individuelle = Number(nombrePersonnes) === 1;
  return (
    naturesAcceptees.find((n) => NATURES_INDIVIDUELLES.includes(n) === individuelle) ?? naturesAcceptees[0]
  );
}
