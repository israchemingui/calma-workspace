"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import AppShell from "@/components/app/AppShell";
import { Notice, Tabs } from "@/components/app/ui";
import { api } from "@/lib/api";
import { ROLE, TYPE_PROFIL } from "@/lib/labels";
import { homeFor } from "@/lib/session";
import { btnPrimary, card } from "@/lib/styles";
import Recherche from "./Recherche";
import MesReservations from "./MesReservations";

const TABS = [
  { value: "reserver", label: "Réserver une salle" },
  { value: "reservations", label: "Mes réservations" },
  { value: "abonnement", label: "Mon abonnement" },
  { value: "notifications", label: "Notifications" },
  { value: "profil", label: "Mon profil" },
];

export default function EspaceClient() {
  const params = useSearchParams();
  const [tab, setTab] = useState("reserver");
  // Incrémenté après chaque réservation pour recharger l'historique
  const [version, setVersion] = useState(0);

  return (
    <AppShell title="Mon espace">
      {({ utilisateur }) =>
        utilisateur.role !== "CLIENT" ? (
          <EspacePersonnel role={utilisateur.role} />
        ) : (
          <>
            <Tabs tabs={TABS} value={tab} onChange={setTab} />
            <div hidden={tab !== "reserver"}>
              <Recherche initial={Object.fromEntries(params)} onReserve={() => setVersion((v) => v + 1)} />
            </div>
            <div hidden={tab !== "reservations"}>
              <MesReservations version={version} />
            </div>
            {tab === "abonnement" && <AbonnementPanel />}
            {tab === "notifications" && <NotificationsPanel />}
            {tab === "profil" && <Profil />}
          </>
        )
      }
    </AppShell>
  );
}

const ESPACES = { GERANT: "l'espace gérant", AGENT_SUIVI: "le planning du jour", AGENT_PAIEMENT: "l'espace paiements" };

/** Le personnel a son propre espace : gérant, planning (agent de suivi), paiements (agent de paiement). */
function EspacePersonnel({ role }) {
  return (
    <div className={card}>
      <p className="text-lg font-medium">Connecté en tant que {ROLE[role]}.</p>
      <Link href={homeFor(role)} className={`${btnPrimary} mt-6`}>Ouvrir {ESPACES[role]}</Link>
      <div className="mt-8"><Profil /></div>
    </div>
  );
}

/** US1.2 : accéder à son espace personnel (GET /api/utilisateurs/moi). */
function Profil() {
  const [profil, setProfil] = useState(null);
  const [erreur, setErreur] = useState(null);

  useEffect(() => {
    let actif = true;
    api("/api/utilisateurs/moi")
      .then((p) => actif && setProfil(p))
      .catch((e) => actif && setErreur(e.message));
    return () => { actif = false; };
  }, []);

  if (erreur) return <Notice notice={{ tone: "error", text: erreur }} />;
  if (!profil) return <p className="text-sm text-muted">Chargement du profil…</p>;

  const lignes = [
    ["Nom", `${profil.prenom} ${profil.nom}`],
    ["Email", profil.email],
    ["Rôle", ROLE[profil.role]],
    ["Profil", TYPE_PROFIL[profil.typeProfil]],
    ["Date de naissance", profil.dateNaissance && new Date(profil.dateNaissance).toLocaleDateString("fr-FR")],
    ["Mineur", profil.mineur == null ? null : profil.mineur ? "Oui" : "Non"],
    ["Établissement", profil.etablissement],
    ["Téléphone", profil.telephone],
    ["Membre depuis", new Date(profil.dateCreation).toLocaleDateString("fr-FR")],
  ].filter(([, v]) => v);

  return (
    <dl className={`${card} grid gap-x-8 gap-y-5 sm:grid-cols-2`}>
      {lignes.map(([k, v]) => (
        <div key={k}>
          <dt className="text-xs uppercase tracking-wide text-muted">{k}</dt>
          <dd className="mt-1 font-medium">{v}</dd>
        </div>
      ))}
    </dl>
  );
}

function NotificationsPanel() {
  const [notifs, setNotifs] = useState([]);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState(null);

  useEffect(() => {
    api("/api/notifications")
      .then((res) => setNotifs(res || []))
      .catch((e) => setErreur(e.message))
      .finally(() => setChargement(false));
  }, []);

  const marquerLu = async (id) => {
    try {
      const maj = await api(`/api/notifications/${id}/lu`, { method: "PATCH" });
      setNotifs((prev) => prev.map((n) => (n.id === id ? maj : n)));
    } catch (e) {
      setErreur(e.message);
    }
  };

  if (chargement) return <p className="text-sm text-muted">Chargement des notifications…</p>;
  return (
    <div className={card}>
      {erreur && <Notice notice={{ tone: "error", text: erreur }} />}
      <h2 className="text-lg font-semibold">Mes notifications</h2>
      {notifs.length === 0 ? (
        <p className="mt-2 text-sm text-muted">Aucune notification pour le moment.</p>
      ) : (
        <ul className="mt-4 space-y-3">
          {notifs.map((n) => (
            <li key={n.id} className="flex items-center justify-between rounded-lg border p-3 text-sm">
              <div>
                <p className={n.lu ? "text-muted" : "font-medium"}>{n.message}</p>
                <span className="text-xs text-muted">{new Date(n.dateCreation).toLocaleString("fr-FR")}</span>
              </div>
              {!n.lu && (
                <button onClick={() => marquerLu(n.id)} className="text-xs font-medium underline">
                  Marquer comme lu
                </button>
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

function AbonnementPanel() {
  const [abo, setAbo] = useState(null);
  const [historique, setHistorique] = useState([]);
  const [chargement, setChargement] = useState(true);
  const [notice, setNotice] = useState(null);

  async function charger() {
    setChargement(true);
    try {
      const [actuel, hist] = await Promise.all([
        api("/api/abonnements/mon-abonnement"),
        api("/api/abonnements/historique"),
      ]);
      setAbo(actuel);
      setHistorique(hist || []);
    } catch (e) {
      setNotice({ tone: "error", text: e.message });
    } finally {
      setChargement(false);
    }
  }

  useEffect(() => { charger(); }, []);

  async function agir(url, method, okMsg) {
    setNotice(null);
    try {
      await api(url, { method });
      setNotice({ tone: "success", text: okMsg });
      await charger();
    } catch (e) {
      setNotice({ tone: "error", text: e.message });
    }
  }

  if (chargement) return <p className="text-sm text-muted">Chargement de l&apos;abonnement…</p>;

  return (
    <div className="space-y-6">
      {notice && <Notice notice={notice} onDismiss={() => setNotice(null)} />}

      <div className={card}>
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-semibold">Abonnement mensuel</h2>
            {abo ? (
              <p className="mt-1 text-sm text-muted">
                Actif du <span className="font-medium text-ink">{abo.dateDebut}</span> au{" "}
                <span className="font-medium text-ink">{abo.dateFin}</span>
              </p>
            ) : (
              <p className="mt-1 text-sm text-muted">Aucun abonnement actif pour le moment.</p>
            )}
          </div>
          {abo ? (
            <button
              type="button"
              onClick={() => agir("/api/abonnements/renouveler", "PATCH", "Abonnement renouvelé d'un mois.")}
              className={btnPrimary}
            >
              Renouveler (1 mois)
            </button>
          ) : (
            <button
              type="button"
              onClick={() => agir("/api/abonnements/souscrire", "POST", "Abonnement mensuel activé.")}
              className={btnPrimary}
            >
              Souscrire (1 mois)
            </button>
          )}
        </div>
      </div>

      {historique.length > 0 && (
        <div className={card}>
          <h3 className="text-base font-semibold">Historique des abonnements</h3>
          <ul className="mt-3 divide-y divide-line text-sm">
            {historique.map((item) => (
              <li key={item.id} className="flex items-center justify-between py-2.5">
                <span>Du {item.dateDebut} au {item.dateFin}</span>
                <span className="text-xs text-muted">{item.actif ? "Actif" : "Expiré"}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
