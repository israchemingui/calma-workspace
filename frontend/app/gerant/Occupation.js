"use client";

import { useEffect, useState } from "react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { TYPE_SALLE, decalerJours, formatMontant, todayIso } from "@/lib/labels";
import { btnSecondary, card } from "@/lib/styles";

const PERIODES = [
  { label: "7 derniers jours", jours: 7 },
  { label: "30 derniers jours", jours: 30 },
  { label: "7 prochains jours", jours: -7 },
];

const pct = (v) => `${v.toLocaleString("fr-FR", { maximumFractionDigits: 1 })} %`;
const h = (v) => `${v.toLocaleString("fr-FR", { maximumFractionDigits: 2 })} h`;

/** US5.2 : suivre l'occupation des salles sur une période (GET /api/occupation). */
export default function Occupation() {
  const [periode, setPeriode] = useState(() => ({ debut: decalerJours(todayIso(), -6), fin: todayIso() }));
  const [donnees, setDonnees] = useState(null);
  const [erreur, setErreur] = useState(null);
  const [vueTableau, setVueTableau] = useState(false);

  useEffect(() => {
    let actif = true;
    api(`/api/occupation?debut=${periode.debut}&fin=${periode.fin}`)
      .then((d) => {
        if (!actif) return;
        setDonnees(d);
        setErreur(null);
      })
      .catch((e) => actif && setErreur(e.message));
    return () => { actif = false; };
  }, [periode]);

  function choisir(jours) {
    const aujourdhui = todayIso();
    setPeriode(jours > 0
      ? { debut: decalerJours(aujourdhui, -(jours - 1)), fin: aujourdhui }
      : { debut: aujourdhui, fin: decalerJours(aujourdhui, -jours - 1) });
  }

  return (
    <div className="space-y-6">
      {/* Filtres : une seule ligne au-dessus des graphiques */}
      <div className={`${card} flex flex-wrap items-end gap-3`}>
        <Field label="Du" type="date" value={periode.debut} onChange={(e) => e.target.value && setPeriode((p) => ({ ...p, debut: e.target.value }))} />
        <Field label="Au" type="date" value={periode.fin} onChange={(e) => e.target.value && setPeriode((p) => ({ ...p, fin: e.target.value }))} />
        {PERIODES.map((p) => (
          <button key={p.label} type="button" onClick={() => choisir(p.jours)} className={`${btnSecondary} px-4 py-2.5`}>{p.label}</button>
        ))}
      </div>

      <Notice notice={erreur && { tone: "error", text: erreur }} />

      {!donnees ? (
        <p className="text-sm text-muted">Chargement…</p>
      ) : (
        <>
          <dl className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <Tuile titre="Taux d'occupation" valeur={pct(donnees.global.tauxOccupation)}
              detail={`${h(donnees.global.heuresReservees)} réservées sur ${h(donnees.global.heuresOuvertes)}`} />
            <Tuile titre="Réservations" valeur={donnees.global.nombreReservations}
              detail={`sur ${donnees.nombreJours} jour${donnees.nombreJours > 1 ? "s" : ""}`} />
            <Tuile titre="Heures réservées" valeur={h(donnees.global.heuresReservees)}
              detail={`${donnees.salles.length} salle${donnees.salles.length > 1 ? "s" : ""} · ${h(donnees.heuresOuverturesParJour)} d'ouverture / jour`} />
            <Tuile titre="Chiffre d'affaires réservé" valeur={formatMontant(donnees.global.chiffreAffaires)}
              detail="réservations confirmées" />
          </dl>

          {donnees.salles.length === 0 ? (
            <Empty>Aucune salle sur cette période.</Empty>
          ) : (
            <>
              <section className={card} aria-labelledby="titre-salles">
                <div className="flex flex-wrap items-baseline justify-between gap-3">
                  <h2 id="titre-salles" className="text-xl font-semibold">Taux d&apos;occupation par salle</h2>
                  <button type="button" onClick={() => setVueTableau((v) => !v)} className={`${btnSecondary} px-4 py-2`} aria-pressed={vueTableau}>
                    {vueTableau ? "Vue graphique" : "Vue tableau"}
                  </button>
                </div>
                {vueTableau ? <TableauSalles salles={donnees.salles} /> : <BarresSalles salles={donnees.salles} />}
              </section>

              <section className={card} aria-labelledby="titre-jours">
                <h2 id="titre-jours" className="text-xl font-semibold">Taux d&apos;occupation par jour (toutes salles)</h2>
                <ColonnesJours jours={donnees.jours} />
              </section>
            </>
          )}
        </>
      )}
    </div>
  );
}

function Tuile({ titre, valeur, detail }) {
  return (
    <div className={card}>
      <dt className="text-xs uppercase tracking-wide text-muted">{titre}</dt>
      <dd className="mt-2 text-3xl font-semibold tabular-nums">{valeur}</dd>
      <dd className="mt-1 text-xs text-muted">{detail}</dd>
    </div>
  );
}

/** Barres horizontales sur une échelle fixe 0–100 %, valeur affichée à côté de chaque barre. */
function BarresSalles({ salles }) {
  const triees = [...salles].sort((a, b) => b.indicateurs.tauxOccupation - a.indicateurs.tauxOccupation);
  return (
    <ul className="mt-6 space-y-4">
      {triees.map((s) => (
        <li key={s.salleId} className="grid items-center gap-x-4 gap-y-1 sm:grid-cols-[12rem_1fr_4.5rem]">
          <div className="min-w-0">
            <p className="truncate text-sm font-medium">{s.salleNom}</p>
            <p className="text-xs text-muted">{TYPE_SALLE[s.type]}{s.active ? "" : " · désactivée"}</p>
          </div>
          <div className="h-3 rounded-full bg-canvas" title={`${s.salleNom} : ${pct(s.indicateurs.tauxOccupation)} — ${h(s.indicateurs.heuresReservees)} sur ${h(s.indicateurs.heuresOuvertes)}, ${s.indicateurs.nombreReservations} réservation(s)`}>
            <div className="h-full rounded-full bg-ink" style={{ width: `${Math.min(100, s.indicateurs.tauxOccupation)}%` }} />
          </div>
          <p className="text-right text-sm font-semibold tabular-nums">{pct(s.indicateurs.tauxOccupation)}</p>
        </li>
      ))}
    </ul>
  );
}

function TableauSalles({ salles }) {
  return (
    <div className="mt-6 overflow-x-auto">
      <table className="w-full text-left text-sm">
        <thead className="text-xs uppercase tracking-wide text-muted">
          <tr>
            <th className="py-2 pr-4 font-medium">Salle</th>
            <th className="py-2 pr-4 text-right font-medium">Réservations</th>
            <th className="py-2 pr-4 text-right font-medium">Heures réservées</th>
            <th className="py-2 pr-4 text-right font-medium">Heures d&apos;ouverture</th>
            <th className="py-2 pr-4 text-right font-medium">Taux</th>
            <th className="py-2 text-right font-medium">Chiffre d&apos;affaires</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-line tabular-nums">
          {salles.map((s) => (
            <tr key={s.salleId}>
              <td className="py-2 pr-4">{s.salleNom} {!s.active && <Badge tone="muted">Désactivée</Badge>}</td>
              <td className="py-2 pr-4 text-right">{s.indicateurs.nombreReservations}</td>
              <td className="py-2 pr-4 text-right">{h(s.indicateurs.heuresReservees)}</td>
              <td className="py-2 pr-4 text-right">{h(s.indicateurs.heuresOuvertes)}</td>
              <td className="py-2 pr-4 text-right font-semibold">{pct(s.indicateurs.tauxOccupation)}</td>
              <td className="py-2 text-right">{formatMontant(s.indicateurs.chiffreAffaires)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

/** Colonnes verticales par jour, échelle 0–100 %, info-bulle au survol et au focus. */
function ColonnesJours({ jours }) {
  const [actif, setActif] = useState(null);
  const max = 100;
  const dense = jours.length > 14;
  const libelle = (iso) => new Date(`${iso}T12:00:00`).toLocaleDateString("fr-FR", { weekday: "short", day: "numeric", month: "short" });

  return (
    <div className="mt-6">
      <div className="relative">
        {/* Grille discrète : 0, 50 et 100 % */}
        <div className="pointer-events-none absolute inset-0 flex flex-col justify-between text-[11px] text-muted" aria-hidden="true">
          {[100, 50, 0].map((v) => (
            <div key={v} className="flex items-center gap-2 border-t border-line first:border-t-0 last:border-t-0">
              <span className="w-9 -translate-y-1/2 bg-white text-right">{v} %</span>
            </div>
          ))}
        </div>
        <ul className="ml-11 flex h-48 items-end gap-0.5 border-b border-line">
          {jours.map((j) => (
            <li key={j.date} className="relative flex h-full flex-1 items-end">
              <button type="button"
                className="flex h-full w-full items-end focus:outline-none"
                onMouseEnter={() => setActif(j.date)} onMouseLeave={() => setActif(null)}
                onFocus={() => setActif(j.date)} onBlur={() => setActif(null)}
                aria-label={`${libelle(j.date)} : ${pct(j.tauxOccupation)}, ${j.nombreReservations} réservation(s), ${h(j.heuresReservees)}`}>
                <span className={`block w-full rounded-t ${actif === j.date ? "bg-ink" : "bg-ink/80"}`}
                  style={{ height: `${Math.max((j.tauxOccupation / max) * 100, j.tauxOccupation > 0 ? 1.5 : 0)}%` }} />
              </button>
              {actif === j.date && (
                <div role="tooltip" className="absolute bottom-full left-1/2 z-10 mb-2 w-max -translate-x-1/2 rounded-2xl bg-ink px-3 py-2 text-xs text-white shadow-lg">
                  <p className="font-medium capitalize">{libelle(j.date)}</p>
                  <p>{pct(j.tauxOccupation)} · {h(j.heuresReservees)}</p>
                  <p>{j.nombreReservations} réservation{j.nombreReservations > 1 ? "s" : ""}</p>
                </div>
              )}
            </li>
          ))}
        </ul>
      </div>
      <ul className="ml-11 mt-2 flex gap-0.5 text-[11px] text-muted" aria-hidden="true">
        {jours.map((j, i) => (
          <li key={j.date} className="flex-1 truncate text-center">
            {!dense || i % Math.ceil(jours.length / 10) === 0 ? libelle(j.date).replace(/\.$/, "") : ""}
          </li>
        ))}
      </ul>
    </div>
  );
}
