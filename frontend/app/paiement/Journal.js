"use client";

import { useEffect, useState } from "react";
import { Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { MODE_PAIEMENT, formatHeure, formatMontant, todayIso } from "@/lib/labels";
import { btnSecondary, card } from "@/lib/styles";
import Recu from "./Recu";

/** US4.2 : suivre les transactions d'une journée (GET /api/paiements?date=). */
export default function Journal({ version }) {
  const [date, setDate] = useState(todayIso);
  const [journal, setJournal] = useState(null);
  const [recu, setRecu] = useState(null);
  const [erreur, setErreur] = useState(null);

  useEffect(() => {
    let actif = true;
    api(`/api/paiements?date=${date}`)
      .then((j) => {
        if (!actif) return;
        setJournal(j);
        setErreur(null);
      })
      .catch((e) => actif && setErreur(e.message));
    return () => { actif = false; };
  }, [date, version]);

  return (
    <div className="space-y-6">
      <Notice notice={erreur && { tone: "error", text: erreur }} />
      {recu && <Recu recu={recu} onFermer={() => setRecu(null)} />}

      <div className={`${card} grid items-end gap-5 sm:grid-cols-3`}>
        <Field label="Journée" type="date" value={date} onChange={(e) => e.target.value && setDate(e.target.value)} />
        <div className="px-2">
          <p className="text-xs uppercase tracking-wide text-muted">Transactions</p>
          <p className="text-2xl font-semibold tabular-nums">{journal?.nombre ?? "—"}</p>
        </div>
        <div className="px-2">
          <p className="text-xs uppercase tracking-wide text-muted">Total encaissé</p>
          <p className="text-2xl font-semibold tabular-nums">{journal ? formatMontant(journal.total) : "—"}</p>
        </div>
      </div>

      {!journal ? (
        <p className="text-sm text-muted">Chargement…</p>
      ) : journal.paiements.length === 0 ? (
        <Empty>Aucun paiement enregistré ce jour-là.</Empty>
      ) : (
        <div className={`${card} overflow-x-auto p-0`}>
          <table className="w-full text-left text-sm">
            <thead className="text-xs uppercase tracking-wide text-muted">
              <tr>
                <th className="px-5 py-3 font-medium">Reçu</th>
                <th className="px-5 py-3 font-medium">Heure</th>
                <th className="px-5 py-3 font-medium">Client</th>
                <th className="px-5 py-3 font-medium">Salle</th>
                <th className="px-5 py-3 font-medium">Mode</th>
                <th className="px-5 py-3 text-right font-medium">Montant</th>
                <th className="px-5 py-3"><span className="sr-only">Actions</span></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line">
              {journal.paiements.map((p) => (
                <tr key={p.paiementId}>
                  <td className="px-5 py-3 font-mono">{p.numeroRecu}</td>
                  <td className="px-5 py-3">{formatHeure(p.datePaiement)}</td>
                  <td className="px-5 py-3">{p.clientNom}</td>
                  <td className="px-5 py-3">{p.salleNom}</td>
                  <td className="px-5 py-3">{MODE_PAIEMENT[p.modePaiement]}</td>
                  <td className="px-5 py-3 text-right tabular-nums">{formatMontant(p.montant)}</td>
                  <td className="px-5 py-3 text-right">
                    <button type="button" onClick={() => setRecu(p)} className={`${btnSecondary} px-4 py-2`}>Reçu</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
