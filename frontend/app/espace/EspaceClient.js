"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import AppShell from "@/components/app/AppShell";
import { Notice, Tabs } from "@/components/app/ui";
import { api } from "@/lib/api";
import { ROLE, TYPE_PROFIL } from "@/lib/labels";
import { btnPrimary, card } from "@/lib/styles";
import Recherche from "./Recherche";
import MesReservations from "./MesReservations";

const TABS = [
  { value: "reserver", label: "Réserver une salle" },
  { value: "reservations", label: "Mes réservations" },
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
            {tab === "profil" && <Profil />}
          </>
        )
      }
    </AppShell>
  );
}

/** Les agents n'ont pas encore d'écran dédié (Sprint 3). */
function EspacePersonnel({ role }) {
  return (
    <div className={card}>
      <p className="text-lg font-medium">Connecté en tant que {ROLE[role]}.</p>
      {role === "GERANT" ? (
        <Link href="/gerant" className={`${btnPrimary} mt-6`}>Ouvrir l&apos;espace gérant</Link>
      ) : (
        <p className="mt-2 text-muted">L&apos;espace agent (planning du jour, paiements) arrive au Sprint 3.</p>
      )}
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
