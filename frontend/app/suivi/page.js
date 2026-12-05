import { Suspense } from "react";
import { ShellFallback } from "@/components/app/AppShell";
import EspaceSuivi from "./EspaceSuivi";

export const metadata = { title: "Planning du jour — Calma WorkSpace" };

/** Espace agent de suivi : planning quotidien filtrable par salle (US5.1). */
export default function SuiviPage() {
  return (
    <Suspense fallback={<ShellFallback />}>
      <EspaceSuivi />
    </Suspense>
  );
}
