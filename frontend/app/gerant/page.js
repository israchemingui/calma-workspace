import { Suspense } from "react";
import { ShellFallback } from "@/components/app/AppShell";
import EspaceGerant from "./EspaceGerant";

export const metadata = { title: "Espace gérant — Calma WorkSpace" };

/** Espace gérant : salles (US2.2, US2.3), personnel (US1.3), équipements. */
export default function GerantPage() {
  return (
    <Suspense fallback={<ShellFallback />}>
      <EspaceGerant />
    </Suspense>
  );
}
