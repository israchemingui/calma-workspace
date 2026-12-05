import { Suspense } from "react";
import { ShellFallback } from "@/components/app/AppShell";
import EspacePaiement from "./EspacePaiement";

export const metadata = { title: "Paiements — Calma WorkSpace" };

/** Espace agent de paiement : encaisser une réservation, émettre un reçu, suivre les transactions (US4.2). */
export default function PaiementPage() {
  return (
    <Suspense fallback={<ShellFallback />}>
      <EspacePaiement />
    </Suspense>
  );
}
