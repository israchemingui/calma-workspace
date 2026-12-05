import { Suspense } from "react";
import { ShellFallback } from "@/components/app/AppShell";
import EspaceGerant from "./EspaceGerant";

export const metadata = { title: "Espace gérant — Calma WorkSpace" };

/** Espace gérant : salles (US2.2, US2.3), tarifs (US4.1), planning (US5.1), occupation (US5.2), personnel (US1.3), équipements. */
export default function GerantPage() {
  return (
    <Suspense fallback={<ShellFallback />}>
      <EspaceGerant />
    </Suspense>
  );
}
