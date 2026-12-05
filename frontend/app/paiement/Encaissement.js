"use client";

import { useState } from "react";
import { Search } from "lucide-react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { MODE_PAIEMENT, NATURE, STATUT, formatDate, formatHeure, formatMontant } from "@/lib/labels";
import { btnPrimary, btnSecondary, card } from "@/lib/styles";
import Recu from "./Recu";

const FILTRES = { A_PAYER: "À payer", PAYEES: "Payées", TOUTES: "Toutes" };

/** US4.2 : rechercher une réservation, enregistrer son paiement et générer le reçu. */
export default function Encaissement({ onEncaisse }) {
  const [criteres, setCriteres] = useState({ q: "", date: "", filtre: "A_PAYER" });
  const [resultats, setResultats] = useState(null);
  const [modes, setModes] = useState({}); // reservationId -> mode de paiement choisi
  const [recu, setRecu] = useState(null);
  const [notice, setNotice] = useState(null);
  const [loading, setLoading] = useState(false);

  const set = (champ) => (e) => setCriteres((c) => ({ ...c, [champ]: e.target.value }));

  async function rechercher(e) {
    e?.preventDefault();
    setLoading(true);
    setNotice(null);
    try {
      const q = new URLSearchParams({ filtre: criteres.filtre });
      if (criteres.q.trim()) q.set("q", criteres.q.trim());
      if (criteres.date) q.set("date", criteres.date);
      setResultats(await api(`/api/paiements/reservations?${q}`));
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    } finally {
      setLoading(false);
    }
  }

  async function encaisser(r) {
    const modePaiement = modes[r.id] ?? "ESPECES";
    if (!window.confirm(`Encaisser ${formatMontant(r.montant)} (${MODE_PAIEMENT[modePaiement]}) pour la réservation n°${r.id} ?`)) return;
    setNotice(null);
    try {
      const nouveauRecu = await api("/api/paiements", { method: "POST", body: { reservationId: r.id, modePaiement } });
      setRecu(nouveauRecu);
      setNotice({ tone: "success", text: `Paiement enregistré : reçu ${nouveauRecu.numeroRecu}.` });
      onEncaisse();
      rechercher();
      window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  async function voirRecu(paiementId) {
    try {
      setRecu(await api(`/api/paiements/${paiementId}/recu`));
      window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  return (
    <div className="space-y-6">
      <Notice notice={notice} onClose={() => setNotice(null)} />
      {recu && <Recu recu={recu} onFermer={() => setRecu(null)} />}

      <form onSubmit={rechercher} className={`${card} grid items-end gap-5 md:grid-cols-6`}>
        <Field label="N° de réservation, client ou salle" placeholder="ex. 42, Amine, amine@mail.tn" value={criteres.q}
          onChange={set("q")} className="md:col-span-3" />
        <Field label="Date (facultatif)" type="date" value={criteres.date} onChange={set("date")} />
        <Field label="Paiement" as="select" value={criteres.filtre} onChange={set("filtre")}>
          {Object.entries(FILTRES).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </Field>
        <button type="submit" disabled={loading} className={btnPrimary}>
          <Search className="h-4 w-4" aria-hidden="true" /> {loading ? "…" : "Rechercher"}
        </button>
      </form>

      {resultats && (resultats.length === 0 ? (
        <Empty>Aucune réservation ne correspond à cette recherche.</Empty>
      ) : (
        <ul className="space-y-3">
          {resultats.map((r) => (
            <li key={r.id} className={card}>
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <p className="text-lg font-semibold">
                    n°{r.id} · {r.clientNom}
                  </p>
                  <p className="text-sm text-muted">{r.clientEmail}{r.clientTelephone ? ` · ${r.clientTelephone}` : ""}</p>
                  <p className="mt-1 text-sm text-muted">
                    {r.salleNom} · {formatDate(r.debut)} · {r.mode === "JOURNEE" ? "journée" : `${formatHeure(r.debut)} – ${formatHeure(r.fin)}`}
                  </p>
                  <p className="text-sm text-muted">{NATURE[r.nature]} · {r.nombrePersonnes} pers.</p>
                </div>
                <div className="text-right">
                  <p className="text-2xl font-semibold tabular-nums">{formatMontant(r.montant)}</p>
                  <div className="mt-1">
                    {r.statut === "ANNULEE" ? <Badge tone="muted">{STATUT.ANNULEE}</Badge>
                      : r.paiement ? <Badge tone="success">Payée · {r.paiement.numeroRecu}</Badge>
                      : <Badge>À payer</Badge>}
                  </div>
                </div>
              </div>
              {r.statut === "CONFIRMEE" && !r.paiement && (
                <div className="mt-4 flex flex-wrap items-end gap-2">
                  <Field label="Mode de paiement" as="select" value={modes[r.id] ?? "ESPECES"}
                    onChange={(e) => setModes((m) => ({ ...m, [r.id]: e.target.value }))} className="w-56">
                    {Object.entries(MODE_PAIEMENT).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
                  </Field>
                  <button type="button" onClick={() => encaisser(r)} className={btnPrimary}>Encaisser</button>
                </div>
              )}
              {r.paiement && (
                <button type="button" onClick={() => voirRecu(r.paiement.id)} className={`${btnSecondary} mt-4`}>Voir le reçu</button>
              )}
            </li>
          ))}
        </ul>
      ))}
    </div>
  );
}
