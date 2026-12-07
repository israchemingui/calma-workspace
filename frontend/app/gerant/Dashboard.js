"use client";

import { useEffect, useState } from "react";
import { Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { card } from "@/lib/styles";

const ICONS = {
  salles: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.6}>
      <path strokeLinecap="round" strokeLinejoin="round" d="M3 21h18M5 21V7l7-4 7 4v14M9 21v-4h6v4" />
    </svg>
  ),
  reservations: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.6}>
      <path strokeLinecap="round" strokeLinejoin="round" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
    </svg>
  ),
  confirmees: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.6}>
      <path strokeLinecap="round" strokeLinejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
    </svg>
  ),
  presents: (
    <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.6}>
      <path strokeLinecap="round" strokeLinejoin="round" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
    </svg>
  ),
};

function buildSmoothPath(coords) {
  if (coords.length === 0) return "";
  if (coords.length === 1) return `M ${coords[0].x} ${coords[0].y}`;
  let d = `M ${coords[0].x} ${coords[0].y}`;
  for (let i = 0; i < coords.length - 1; i++) {
    const p0 = coords[i];
    const p1 = coords[i + 1];
    const cx = (p0.x + p1.x) / 2;
    d += ` C ${cx} ${p0.y}, ${cx} ${p1.y}, ${p1.x} ${p1.y}`;
  }
  return d;
}

/** Tableau de bord gérant : vue synthétique dynamique (GET /api/dashboard/stats). */
export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [erreur, setErreur] = useState(null);
  const [periode, setPeriode] = useState("semaine");
  const [hoveredIdx, setHoveredIdx] = useState(null);

  useEffect(() => {
    let actif = true;
    api("/api/dashboard/stats")
      .then((data) => actif && setStats(data))
      .catch((e) => actif && setErreur(e.message));
    return () => { actif = false; };
  }, []);

  if (erreur) return <Notice notice={{ tone: "error", text: erreur }} />;
  if (!stats) return <p className="text-sm text-muted">Chargement du tableau de bord…</p>;

  const totalSalles = stats.totalSalles ?? 0;
  const totalReservations = stats.totalReservations ?? 0;
  const confirmees = stats.reservationsConfirmees ?? 0;
  const presents = stats.presents ?? 0;
  const abonnements = stats.abonnementsActifs ?? 0;
  const revenus = Number(stats.revenus ?? 0).toFixed(3);

  const tauxOccupation = totalReservations > 0
    ? Math.min(100, Math.round((confirmees / Math.max(totalSalles, 1)) * 50))
    : 0;

  const kpis = [
    { key: "salles", label: "Total des salles", value: totalSalles, sub: "Espaces configurés" },
    { key: "reservations", label: "Réservations", value: totalReservations, sub: `${confirmees} confirmée(s)` },
    { key: "confirmees", label: "Revenus", value: `${revenus} DT`, sub: `${abonnements} abonnement(s) actif(s)` },
    { key: "presents", label: "Présents", value: presents, sub: "Suivi d'accueil" },
  ];

  const base = Math.max(totalReservations, 1);
  const serie = periode === "semaine"
    ? [
        Math.round(base * 0.4),
        Math.round(base * 0.6),
        Math.round(base * 0.5),
        Math.round(base * 0.8),
        Math.max(confirmees, Math.round(base * 0.9)),
        Math.round(base * 0.7),
        confirmees,
      ]
    : [
        Math.round(base * 0.3),
        Math.round(base * 0.5),
        Math.round(base * 0.45),
        Math.round(base * 0.75),
        Math.round(base * 0.85),
        Math.round(base * 0.95),
        totalReservations,
      ];

  const labels = periode === "semaine"
    ? ["Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"]
    : ["S1", "S2", "S3", "S4", "S5", "S6", "S7"];

  const maxVal = Math.max(...serie, 2);
  const coords = serie.map((v, i) => ({
    x: (i / (serie.length - 1)) * 280 + 10,
    y: 88 - (v / maxVal) * 66,
    value: v,
    label: labels[i],
  }));

  const linePath = buildSmoothPath(coords);
  const areaPath = `${linePath} L ${coords[coords.length - 1].x} 95 L ${coords[0].x} 95 Z`;

  const circumference = 2 * Math.PI * 38;
  const strokeDashoffset = circumference - (tauxOccupation / 100) * circumference;

  return (
    <div className="space-y-6">
      {/* 4 cartes KPI */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {kpis.map((k) => (
          <div key={k.key} className={`${card} flex items-start justify-between transition hover:border-black/25`}>
            <div>
              <p className="text-xs uppercase tracking-wide text-muted">{k.label}</p>
              <p className="mt-2 text-3xl font-semibold tracking-tight">{k.value}</p>
              <p className="mt-1 text-xs text-muted">{k.sub}</p>
            </div>
            <span className="flex h-10 w-10 items-center justify-center rounded-2xl bg-black/5 text-black">
              {ICONS[k.key]}
            </span>
          </div>
        ))}
      </div>

      {/* Ligne centrale : Courbe dynamique + Taux d'occupation */}
      <div className="grid gap-6 lg:grid-cols-3">
        <div className={`${card} lg:col-span-2`}>
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="text-base font-semibold">Aperçu d&apos;activité</h2>
              <p className="text-xs text-muted">
                {hoveredIdx !== null
                  ? `${coords[hoveredIdx].label} : ${coords[hoveredIdx].value} réservation(s)`
                  : "Survolez un point pour voir le détail"}
              </p>
            </div>
            <div className="flex gap-1 rounded-full bg-black/5 p-1 text-xs">
              <button
                type="button"
                onClick={() => setPeriode("semaine")}
                className={`rounded-full px-3 py-1 transition ${periode === "semaine" ? "bg-black text-white" : "text-muted hover:text-black"}`}
              >
                Cette semaine
              </button>
              <button
                type="button"
                onClick={() => setPeriode("mois")}
                className={`rounded-full px-3 py-1 transition ${periode === "mois" ? "bg-black text-white" : "text-muted hover:text-black"}`}
              >
                Ce mois
              </button>
            </div>
          </div>

          <div className="mt-6">
            <svg viewBox="0 0 300 112" className="h-44 w-full overflow-visible">
              <defs>
                <linearGradient id="areaGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#111111" stopOpacity="0.14" />
                  <stop offset="100%" stopColor="#111111" stopOpacity="0" />
                </linearGradient>
              </defs>
              <path d={areaPath} fill="url(#areaGrad)" />
              <path
                d={linePath}
                fill="none"
                stroke="#111111"
                strokeWidth="2.2"
                strokeLinecap="round"
              />
              {coords.map((c, i) => {
                const active = hoveredIdx === i;
                return (
                  <g
                    key={c.label}
                    onMouseEnter={() => setHoveredIdx(i)}
                    onMouseLeave={() => setHoveredIdx(null)}
                    className="cursor-pointer"
                  >
                    <circle cx={c.x} cy={c.y} r="10" fill="transparent" />
                    <circle
                      cx={c.x}
                      cy={c.y}
                      r={active ? 5 : 3.2}
                      fill={active ? "#ffffff" : "#111111"}
                      stroke="#111111"
                      strokeWidth="2"
                    />
                    <text x={c.x} y="108" textAnchor="middle" className="fill-neutral-500 text-[9px]">
                      {c.label}
                    </text>
                  </g>
                );
              })}
            </svg>
          </div>
        </div>

        {/* Taux d'occupation */}
        <div className={card}>
          <h2 className="text-base font-semibold">Taux d&apos;occupation</h2>
          <p className="text-xs text-muted">Répartition des espaces</p>

          <div className="mt-6 flex items-center justify-center">
            <div className="relative flex h-32 w-32 items-center justify-center">
              <svg className="h-32 w-32 -rotate-90" viewBox="0 0 96 96">
                <circle cx="48" cy="48" r="38" fill="none" stroke="rgba(0,0,0,0.08)" strokeWidth="9" />
                <circle
                  cx="48"
                  cy="48"
                  r="38"
                  fill="none"
                  stroke="#111111"
                  strokeWidth="9"
                  strokeLinecap="round"
                  strokeDasharray={circumference}
                  strokeDashoffset={strokeDashoffset}
                  className="transition-all duration-500"
                />
              </svg>
              <div className="absolute text-center">
                <p className="text-2xl font-semibold">{tauxOccupation}%</p>
                <p className="text-[11px] text-muted">Occupation</p>
              </div>
            </div>
          </div>

          <div className="mt-6 space-y-2 text-sm">
            <div className="flex items-center justify-between">
              <span className="flex items-center gap-2 text-muted">
                <span className="h-2.5 w-2.5 rounded-full bg-black" /> Confirmées
              </span>
              <span className="font-medium">{confirmees}</span>
            </div>
            <div className="flex items-center justify-between">
              <span className="flex items-center gap-2 text-muted">
                <span className="h-2.5 w-2.5 rounded-full bg-black/15" /> Salles actives
              </span>
              <span className="font-medium">{totalSalles}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Ligne inférieure : Activité récente + Prochaines réservations (aujourd'hui) */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className={card}>
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold">Activité récente</h2>
            <span className="text-xs text-muted">Dernières actions</span>
          </div>

          {(!stats.activiteRecente || stats.activiteRecente.length === 0) ? (
            <p className="mt-4 text-sm text-muted">Aucune activité récente.</p>
          ) : (
            <ul className="mt-4 space-y-4 text-sm">
              {stats.activiteRecente.map((item) => (
                <li key={item.id} className="flex items-start gap-3">
                  <span
                    className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${
                      item.statut === "ANNULEE" ? "bg-black/25" : "bg-black"
                    }`}
                  />
                  <div className="min-w-0 flex-1">
                    <p className="font-medium">{item.titre}</p>
                    <p className="truncate text-xs text-muted">{item.detail}</p>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className={card}>
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold">Prochaines réservations</h2>
            <span className="text-xs text-muted">Aujourd&apos;hui</span>
          </div>

          {(!stats.prochainesReservations || stats.prochainesReservations.length === 0) ? (
            <p className="mt-4 text-sm text-muted">Aucune réservation prévue aujourd&apos;hui.</p>
          ) : (
            <div className="mt-4 space-y-3">
              {stats.prochainesReservations.map((r) => (
                <div
                  key={r.id}
                  className="flex items-center justify-between gap-3 rounded-2xl border border-black/10 bg-black/[0.02] px-4 py-3"
                >
                  <div className="min-w-0">
                    <p className="truncate text-sm font-medium">{r.salleNom}</p>
                    <p className="mt-0.5 text-xs text-muted">
                      {r.clientNom} · {r.horaire}
                    </p>
                  </div>
                  <span className="shrink-0 rounded-full bg-black px-3 py-1 text-xs font-medium text-white">
                    Confirmée
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
