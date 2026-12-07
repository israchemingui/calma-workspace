"use client";

import { useState } from "react";
import AppShell from "@/components/app/AppShell";
import AccesReserve from "@/components/app/AccesReserve";
import { Tabs } from "@/components/app/ui";
import Encaissement from "./Encaissement";
import Journal from "./Journal";

const TABS = [
  { value: "encaisser", label: "Encaisser une réservation" },
  { value: "journal", label: "Transactions" },
];

export default function EspacePaiement() {
  const [tab, setTab] = useState("encaisser");
  // Incrémenté après chaque encaissement pour recharger le journal
  const [version, setVersion] = useState(0);

  return (
    <AppShell title="Paiements">
      {({ utilisateur }) => (
        <AccesReserve role={utilisateur.role} autorises={["AGENT_PAIEMENT", "GERANT"]} libelle="aux agents de paiement">
          <Tabs tabs={TABS} value={tab} onChange={setTab} />
          <div hidden={tab !== "encaisser"}>
            <Encaissement onEncaisse={() => setVersion((v) => v + 1)} />
          </div>
          {tab === "journal" && <Journal version={version} />}
        </AccesReserve>
      )}
    </AppShell>
  );
}
