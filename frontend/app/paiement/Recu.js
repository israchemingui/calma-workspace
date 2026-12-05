"use client";

import { Printer } from "lucide-react";
import { MODE_PAIEMENT, NATURE, TYPE_SALLE, formatDate, formatDateHeure, formatHeure, formatMontant } from "@/lib/labels";
import { btnPrimary, btnSecondary, card } from "@/lib/styles";

/** US4.2 : reçu de paiement imprimable (seule cette zone sort à l'impression, voir globals.css). */
export default function Recu({ recu, onFermer }) {
  const lignes = [
    ["Réservation", `n°${recu.reservationId}`],
    ["Client", `${recu.clientNom} (${recu.clientEmail})`],
    ["Salle", `${recu.salleNom} — ${TYPE_SALLE[recu.typeSalle]}`],
    ["Date", formatDate(recu.debut)],
    ["Créneau", recu.mode === "JOURNEE" ? `Journée (${formatHeure(recu.debut)} – ${formatHeure(recu.fin)})` : `${formatHeure(recu.debut)} – ${formatHeure(recu.fin)}`],
    ["Nature", `${NATURE[recu.nature]} · ${recu.nombrePersonnes} pers.`],
    ["Mode de paiement", MODE_PAIEMENT[recu.modePaiement]],
    ["Encaissé par", recu.agent],
  ];

  return (
    <section className={`${card} zone-impression space-y-5`} aria-label={`Reçu ${recu.numeroRecu}`}>
      <header className="flex flex-wrap items-start justify-between gap-4 border-b border-line pb-4">
        <div>
          <p className="text-xl font-semibold tracking-tight">Calma <span className="text-muted">WorkSpace</span></p>
          <p className="text-sm text-muted">Reçu de paiement</p>
        </div>
        <div className="text-right">
          <p className="font-mono text-lg font-semibold">{recu.numeroRecu}</p>
          <p className="text-sm text-muted">{formatDateHeure(recu.datePaiement)}</p>
        </div>
      </header>
      <dl className="grid gap-x-8 gap-y-3 text-sm sm:grid-cols-2">
        {lignes.map(([k, v]) => (
          <div key={k}>
            <dt className="text-xs uppercase tracking-wide text-muted">{k}</dt>
            <dd className="mt-0.5 font-medium">{v}</dd>
          </div>
        ))}
      </dl>
      <div className="flex items-baseline justify-between border-t border-line pt-4">
        <span className="text-sm uppercase tracking-wide text-muted">Montant payé</span>
        <span className="text-3xl font-semibold tabular-nums">{formatMontant(recu.montant)}</span>
      </div>
      <div className="flex flex-wrap gap-2 print:hidden">
        <button type="button" onClick={() => window.print()} className={btnPrimary}>
          <Printer className="h-4 w-4" aria-hidden="true" /> Imprimer le reçu
        </button>
        {onFermer && <button type="button" onClick={onFermer} className={btnSecondary}>Fermer</button>}
      </div>
    </section>
  );
}
