"use client";

import Link from "next/link";
import { useState } from "react";
import AppShell from "@/components/app/AppShell";
import { Tabs } from "@/components/app/ui";
import { btnPrimary, card } from "@/lib/styles";
import Salles from "./Salles";
import Personnel from "./Personnel";
import Equipements from "./Equipements";

const TABS = [
  { value: "salles", label: "Salles" },
  { value: "personnel", label: "Personnel" },
  { value: "equipements", label: "Équipements" },
];

export default function EspaceGerant() {
  const [tab, setTab] = useState("salles");

  return (
    <AppShell title="Espace gérant">
      {({ utilisateur }) =>
        utilisateur.role !== "GERANT" ? (
          <div className={card}>
            <p>Cet espace est réservé au gérant.</p>
            <Link href="/espace" className={`${btnPrimary} mt-6`}>Aller à mon espace</Link>
          </div>
        ) : (
          <>
            <Tabs tabs={TABS} value={tab} onChange={setTab} />
            {tab === "salles" && <Salles />}
            {tab === "personnel" && <Personnel moi={utilisateur} />}
            {tab === "equipements" && <Equipements />}
          </>
        )
      }
    </AppShell>
  );
}
