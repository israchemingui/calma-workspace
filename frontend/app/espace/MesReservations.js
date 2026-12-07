"use client";

import { useEffect, useState } from "react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { HORAIRES, NATURE, STATUT, TYPE_SALLE, formatDate, formatHeure, formatMontant, todayIso } from "@/lib/labels";
import { btnPrimary, btnSecondary, card } from "@/lib/styles";

/** US3.3 : historique, modification et annulation de ses réservations. */
export default function MesReservations({ version }) {
  const [reservations, setReservations] = useState(null);
  const [rechargement, setRechargement] = useState(0);
  const [notice, setNotice] = useState(null);
  const [enEdition, setEnEdition] = useState(null); // id de la réservation modifiée

  useEffect(() => {
    let actif = true;
    api("/api/reservations/mes-reservations")
      .then((r) => actif && setReservations(r))
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
  }, [version, rechargement]);

  const recharger = () => setRechargement((n) => n + 1);

  async function annuler(r) {
    if (!window.confirm(`Annuler la réservation de ${r.salleNom} ?`)) return;
    try {
      await api(`/api/reservations/${r.id}/annulation`, { method: "PATCH" });
      setNotice({ tone: "success", text: "Réservation annulée." });
      recharger();
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  if (!reservations) return <><Notice notice={notice} /><p className="text-sm text-muted">Chargement…</p></>;

  return (
    <div className="space-y-4">
      <Notice notice={notice} onClose={() => setNotice(null)} />
      {reservations.length === 0 ? (
        <Empty>Vous n&apos;avez encore aucune réservation.</Empty>
      ) : (
        <ul className="space-y-3">
          {reservations.map((r) => (
            <li key={r.id} className={card}>
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <p className="text-lg font-semibold">{r.salleNom}</p>
                  <p className="text-sm text-muted">
                    {formatDate(r.debut)} · {r.mode === "JOURNEE" ? "journée" : `${formatHeure(r.debut)} – ${formatHeure(r.fin)}`}
                  </p>
                  <p className="mt-1 text-sm text-muted">
                    {TYPE_SALLE[r.typeSalle]} · {NATURE[r.nature]} · {r.nombrePersonnes} pers.
                  </p>
                </div>
                <div className="flex flex-col items-end gap-2">
                  <div className="flex gap-2">
                    <Badge tone={r.statut === "CONFIRMEE" ? "success" : "muted"}>{STATUT[r.statut]}</Badge>
                    {r.payee && <Badge tone="dark">Payée</Badge>}
                  </div>
                  <p className="text-lg font-semibold tabular-nums">{formatMontant(r.montant)}</p>
                </div>
              </div>
              {r.payee && r.statut === "CONFIRMEE" && (
                <p className="mt-3 text-xs text-muted">Réservation payée : pour la modifier ou l&apos;annuler, adressez-vous à l&apos;accueil.</p>
              )}
              {r.modifiable && enEdition !== r.id && (
                <div className="mt-4 flex flex-wrap gap-2">
                  <button type="button" onClick={() => setEnEdition(r.id)} className={btnSecondary}>Modifier</button>
                  <button type="button" onClick={() => annuler(r)} className={btnSecondary}>Annuler</button>
                </div>
              )}
              {enEdition === r.id && (
                <Modification
                  reservation={r}
                  onFermer={() => setEnEdition(null)}
                  onModifiee={() => {
                    setEnEdition(null);
                    setNotice({ tone: "success", text: "Réservation modifiée." });
                    recharger();
                  }}
                />
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

/** PUT /api/reservations/{id} : même salle et même nature, nouveau créneau / effectif. */
function Modification({ reservation: r, onFermer, onModifiee }) {
  const [form, setForm] = useState({
    date: r.debut.slice(0, 10),
    journee: r.mode === "JOURNEE",
    heureDebut: formatHeure(r.debut),
    heureFin: r.mode === "JOURNEE" ? "12:00" : formatHeure(r.fin),
    nombrePersonnes: String(r.nombrePersonnes),
  });
  const [erreur, setErreur] = useState(null);
  const set = (champ) => (e) => setForm((f) => ({ ...f, [champ]: e.target.type === "checkbox" ? e.target.checked : e.target.value }));

  async function enregistrer(e) {
    e.preventDefault();
    setErreur(null);
    try {
      await api(`/api/reservations/${r.id}`, {
        method: "PUT",
        body: {
          salleId: r.salleId,
          nature: r.nature,
          mode: form.journee ? "JOURNEE" : "HEURE",
          date: form.date,
          heureDebut: form.journee ? null : form.heureDebut,
          heureFin: form.journee ? null : form.heureFin,
          nombrePersonnes: Number(form.nombrePersonnes),
        },
      });
      onModifiee();
    } catch (err) {
      setErreur(err.message);
    }
  }

  return (
    <form onSubmit={enregistrer} className="mt-5 grid gap-4 rounded-3xl bg-canvas p-4 sm:grid-cols-4">
      <div className="sm:col-span-4">
        <Notice notice={erreur && { tone: "error", text: erreur }} />
      </div>
      <Field label="Date" type="date" min={todayIso()} value={form.date} onChange={set("date")} />
      <Field label="Début" as="select" value={form.heureDebut} onChange={set("heureDebut")} disabled={form.journee}>
        {HORAIRES.slice(0, -2).map((h) => <option key={h}>{h}</option>)}
      </Field>
      <Field label="Fin" as="select" value={form.heureFin} onChange={set("heureFin")} disabled={form.journee}>
        {HORAIRES.slice(2).map((h) => <option key={h}>{h}</option>)}
      </Field>
      <Field label="Personnes" type="number" min={1} value={form.nombrePersonnes} onChange={set("nombrePersonnes")} />
      <label className="flex items-center gap-2 text-sm sm:col-span-2">
        <input type="checkbox" checked={form.journee} onChange={set("journee")} className="h-4 w-4 accent-ink" />
        Toute la journée
      </label>
      <div className="flex gap-2 sm:col-span-2 sm:justify-end">
        <button type="button" onClick={onFermer} className={btnSecondary}>Fermer</button>
        <button type="submit" className={btnPrimary}>Enregistrer</button>
      </div>
    </form>
  );
}
