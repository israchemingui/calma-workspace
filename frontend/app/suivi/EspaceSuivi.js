"use client";

import AppShell from "@/components/app/AppShell";
import AccesReserve from "@/components/app/AccesReserve";
import PlanningJour from "@/components/app/PlanningJour";

export default function EspaceSuivi() {
  return (
    <AppShell title="Planning du jour">
      {({ utilisateur }) => (
        <AccesReserve role={utilisateur.role} autorises={["AGENT_SUIVI", "GERANT"]} libelle="aux agents de suivi">
          <PlanningJour />
        </AccesReserve>
      )}
    </AppShell>
  );
}
