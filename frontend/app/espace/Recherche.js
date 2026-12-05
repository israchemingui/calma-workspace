"use client";

import { useEffect, useState } from "react";
import { Users } from "lucide-react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { HORAIRES, NATURE, TYPE_SALLE, estimerPrix, formatHeure, formatMontant, natureParDefaut, todayIso } from "@/lib/labels";
import { btnPrimary, btnSecondary, card } from "@/lib/styles";

/** Critères initiaux à partir de l'URL (remplie par la barre de réservation de l'accueil). */
function criteresDepuis(initial) {
  return {
    date: initial.date || todayIso(),
    journee: Boolean(initial.date) && !initial.heureDebut,
    heureDebut: initial.heureDebut || "10:00",
    heureFin: initial.heureFin || "12:00",
    nombrePersonnes: initial.nombrePersonnes || "1",
    nature: initial.nature || "",
    type: initial.type || "",
  };
}

/** US3.1 : GET /api/salles/disponibles, puis filtre éventuel par type de salle. */
async function rechercher(c) {
  const q = new URLSearchParams({ date: c.date, nombrePersonnes: c.nombrePersonnes });
  if (!c.journee) {
    q.set("heureDebut", c.heureDebut);
    q.set("heureFin", c.heureFin);
  }
  if (c.nature) q.set("nature", c.nature);
  const salles = await api(`/api/salles/disponibles?${q}`);
  return c.type ? salles.filter((s) => s.type === c.type) : salles;
}

export default function Recherche({ initial, onReserve }) {
  const [criteres, setCriteres] = useState(() => criteresDepuis(initial));
  const [resultats, setResultats] = useState(null);
  const [notice, setNotice] = useState(null);
  const [loading, setLoading] = useState(false);
  const [planning, setPlanning] = useState({}); // salleId -> planning du jour
  const [tarifs, setTarifs] = useState({}); // typeSalle -> tarif (US4.1), pour afficher le prix

  useEffect(() => {
    let actif = true;
    api("/api/tarifs")
      .then((t) => actif && setTarifs(Object.fromEntries(t.map((x) => [x.typeSalle, x]))))
      .catch(() => {});
    return () => { actif = false; };
  }, []);

  // Recherche automatique si l'on arrive depuis la barre de réservation
  useEffect(() => {
    if (!initial.date) return;
    let actif = true;
    rechercher(criteresDepuis(initial))
      .then((r) => actif && setResultats(r))
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
    // eslint-disable-next-line react-hooks/exhaustive-deps -- une seule fois, au chargement
  }, []);

  const set = (champ) => (e) =>
    setCriteres((c) => ({ ...c, [champ]: e.target.type === "checkbox" ? e.target.checked : e.target.value }));

  async function lancer(e) {
    e?.preventDefault();
    setLoading(true);
    setNotice(null);
    setPlanning({});
    try {
      setResultats(await rechercher(criteres));
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    } finally {
      setLoading(false);
    }
  }

  /** US3.2 : POST /api/reservations. */
  async function reserver(salle) {
    const nature = criteres.nature || natureParDefaut(salle.naturesAcceptees, criteres.nombrePersonnes);
    setNotice(null);
    try {
      const r = await api("/api/reservations", {
        method: "POST",
        body: {
          salleId: salle.id,
          nature,
          mode: criteres.journee ? "JOURNEE" : "HEURE",
          date: criteres.date,
          heureDebut: criteres.journee ? null : criteres.heureDebut,
          heureFin: criteres.journee ? null : criteres.heureFin,
          nombrePersonnes: Number(criteres.nombrePersonnes),
        },
      });
      setNotice({
        tone: "success",
        text: `Réservation confirmée : ${r.salleNom}, ${new Date(r.debut).toLocaleDateString("fr-FR")} de ${formatHeure(r.debut)} à ${formatHeure(r.fin)} (${NATURE[r.nature]}). Montant : ${formatMontant(r.montant)}, à régler à l'accueil.`,
      });
      onReserve();
      setResultats(await rechercher(criteres));
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  async function basculerPlanning(salleId) {
    if (planning[salleId]) {
      setPlanning(({ [salleId]: _, ...reste }) => reste);
      return;
    }
    try {
      const p = await api(`/api/salles/${salleId}/planning?date=${criteres.date}`);
      setPlanning((pl) => ({ ...pl, [salleId]: p }));
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  return (
    <div className="space-y-6">
      <form onSubmit={lancer} className={`${card} grid gap-5 md:grid-cols-6`}>
        <Field label="Date" type="date" min={todayIso()} required value={criteres.date} onChange={set("date")} className="md:col-span-2" />
        <Field label="Début" as="select" value={criteres.heureDebut} onChange={set("heureDebut")} disabled={criteres.journee}>
          {HORAIRES.slice(0, -2).map((h) => <option key={h}>{h}</option>)}
        </Field>
        <Field label="Fin" as="select" value={criteres.heureFin} onChange={set("heureFin")} disabled={criteres.journee}>
          {HORAIRES.slice(2).map((h) => <option key={h}>{h}</option>)}
        </Field>
        <Field label="Personnes" type="number" min={1} max={100} required value={criteres.nombrePersonnes} onChange={set("nombrePersonnes")}
          className="md:col-span-2" />
        <Field label="Nature" as="select" value={criteres.nature} onChange={set("nature")} className="md:col-span-2">
          <option value="">Toutes</option>
          {Object.entries(NATURE).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </Field>
        <Field label="Type de salle" as="select" value={criteres.type} onChange={set("type")} className="md:col-span-2">
          <option value="">Tous</option>
          {Object.entries(TYPE_SALLE).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </Field>
        <label className="flex items-center gap-2 self-end pb-3 text-sm md:col-span-2">
          <input type="checkbox" checked={criteres.journee} onChange={set("journee")} className="h-4 w-4 accent-ink" />
          Toute la journée (08:00 – 22:00)
        </label>
        <button type="submit" disabled={loading} className={`${btnPrimary} md:col-span-6`}>
          {loading ? "Recherche…" : "Voir les salles disponibles"}
        </button>
      </form>

      <Notice notice={notice} onClose={() => setNotice(null)} />

      {resultats && (resultats.length === 0 ? (
        <Empty>Aucune salle disponible pour ces critères. Essayez un autre créneau ou un autre nombre de personnes.</Empty>
      ) : (
        <ul className="grid gap-4 md:grid-cols-2">
          {resultats.map((s) => (
            <li key={s.id} className={card}>
              <div className="flex items-start justify-between gap-4">
                <div>
                  <h3 className="text-lg font-semibold">{s.nom}</h3>
                  <p className="text-sm text-muted">{TYPE_SALLE[s.type]}</p>
                </div>
                <Badge><Users className="mr-1 h-3.5 w-3.5" aria-hidden="true" />{s.capacite} pers.</Badge>
              </div>
              <Prix tarif={tarifs[s.type]} criteres={criteres} />
              {s.description && <p className="mt-3 text-sm text-muted">{s.description}</p>}
              {s.equipements.length > 0 && (
                <ul className="mt-4 flex flex-wrap gap-2" aria-label="Équipements">
                  {s.equipements.map((e) => <li key={e.id}><Badge tone="muted">{e.nom}</Badge></li>)}
                </ul>
              )}
              <div className="mt-5 flex flex-wrap gap-2">
                <button type="button" onClick={() => reserver(s)} className={btnPrimary}>Réserver ce créneau</button>
                <button type="button" onClick={() => basculerPlanning(s.id)} className={btnSecondary} aria-expanded={Boolean(planning[s.id])}>
                  {planning[s.id] ? "Masquer le planning" : "Planning du jour"}
                </button>
              </div>
              {planning[s.id] && <Planning planning={planning[s.id]} />}
            </li>
          ))}
        </ul>
      ))}
    </div>
  );
}

/** US4.1 : prix estimé du créneau recherché, d'après le tarif du type de salle. */
function Prix({ tarif, criteres }) {
  const prix = estimerPrix(tarif, criteres.journee, criteres.heureDebut, criteres.heureFin);
  if (prix == null) return null;
  return (
    <p className="mt-3 text-sm">
      <span className="text-lg font-semibold tabular-nums">{formatMontant(prix)}</span>
      <span className="text-muted"> {criteres.journee ? "la journée" : `· ${formatMontant(tarif.tarifHoraire)} / h`}</span>
    </p>
  );
}

/** Créneaux occupés et libres d'une salle (temps de battement déjà déduit). */
function Planning({ planning }) {
  const plage = (c) => `${formatHeure(c.debut)} – ${formatHeure(c.fin)}`;
  return (
    <div className="mt-5 grid gap-4 rounded-3xl bg-canvas p-4 text-sm sm:grid-cols-2">
      <div>
        <p className="mb-2 font-medium">Créneaux libres</p>
        {planning.libres.length ? planning.libres.map((c) => <p key={c.debut} className="text-emerald-800">{plage(c)}</p>)
          : <p className="text-muted">Aucun</p>}
      </div>
      <div>
        <p className="mb-2 font-medium">Déjà réservé</p>
        {planning.occupes.length ? planning.occupes.map((c) => <p key={c.debut} className="text-muted">{plage(c)}</p>)
          : <p className="text-muted">Aucune réservation</p>}
      </div>
    </div>
  );
}
