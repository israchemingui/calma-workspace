import { Suspense } from "react";
import { ShellFallback } from "@/components/app/AppShell";
import EspaceClient from "./EspaceClient";

export const metadata = { title: "Mon espace — Calma WorkSpace" };

/** Espace client : rechercher et réserver une salle, suivre ses réservations (US3.1 à US3.3). */
export default function EspacePage() {
  return (
    <Suspense fallback={<ShellFallback />}>
      <EspaceClient />
    </Suspense>
  );
}
