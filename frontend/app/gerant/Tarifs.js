"use client";

import { useEffect, useState } from "react";
import { Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { TYPE_SALLE, formatDateHeure, formatMontant } from "@/lib/labels";
import { btnPrimary, card } from "@/lib/styles";

/** US4.1 : définir et modifier le tarif horaire et journalier de chaque type de salle. */
export default function Tarifs() {
  const [tarifs, setTarifs] = useState(null);
  const [saisies, setSaisies] = useState({}); // type -> { tarifHoraire, tarifJournalier } en cours de saisie
  const [notice, setNotice] = useState(null);

  useEffect(() => {
    let actif = true;
    api("/api/tarifs")
      .then((t) => {
        if (!actif) return;
        setTarifs(t);
        setSaisies(Object.fromEntries(t.map((x) => [x.typeSalle, { tarifHoraire: String(x.tarifHoraire), tarifJournalier: String(x.tarifJournalier) }])));
      })
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
  }, []);

  const set = (type, champ) => (e) => setSaisies((s) => ({ ...s, [type]: { ...s[type], [champ]: e.target.value } }));

  async function enregistrer(e, type) {
    e.preventDefault();
    setNotice(null);
    try {
      const maj = await api(`/api/tarifs/${type}`, {
        method: "PUT",
        body: { tarifHoraire: Number(saisies[type].tarifHoraire), tarifJournalier: Number(saisies[type].tarifJournalier) },
      });
      setTarifs((ts) => ts.map((t) => (t.typeSalle === type ? maj : t)));
      setNotice({ tone: "success", text: `Tarif « ${TYPE_SALLE[type]} » enregistré : ${formatMontant(maj.tarifHoraire)} / h, ${formatMontant(maj.tarifJournalier)} / jour.` });
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  if (!tarifs) return <><Notice notice={notice} /><p className="text-sm text-muted">Chargement…</p></>;

  return (
    <div className="space-y-6">
      <Notice notice={notice} onClose={() => setNotice(null)} />
      <p className="text-sm text-muted">
        Le prix d&apos;une réservation est calculé au moment où elle est faite : tarif horaire × durée, ou tarif journalier
        pour une réservation à la journée. Modifier un tarif ne change pas le prix des réservations existantes.
      </p>
      <ul className="grid gap-4 md:grid-cols-2">
        {tarifs.map((t) => (
          <li key={t.typeSalle}>
            <form onSubmit={(e) => enregistrer(e, t.typeSalle)} className={`${card} grid gap-4 sm:grid-cols-2`}>
              <div className="sm:col-span-2">
                <h3 className="text-lg font-semibold">{TYPE_SALLE[t.typeSalle]}</h3>
                {t.dateModification && <p className="text-xs text-muted">Modifié le {formatDateHeure(t.dateModification)}</p>}
              </div>
              <Field label="Tarif horaire (DT)" type="number" min="0.001" step="0.001" required
                value={saisies[t.typeSalle]?.tarifHoraire ?? ""} onChange={set(t.typeSalle, "tarifHoraire")} />
              <Field label="Tarif journalier (DT)" type="number" min="0.001" step="0.001" required
                value={saisies[t.typeSalle]?.tarifJournalier ?? ""} onChange={set(t.typeSalle, "tarifJournalier")} />
              <button type="submit" className={`${btnPrimary} sm:col-span-2`}>Enregistrer</button>
            </form>
          </li>
        ))}
      </ul>
    </div>
  );
}
