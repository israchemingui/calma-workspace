"use client";

import { useEffect, useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { NATURE, STATUT, TYPE_SALLE, decalerJours, formatDate, formatHeure, formatMontant, todayIso } from "@/lib/labels";
import { btnSecondary, card } from "@/lib/styles";

const minutes = (hhmm) => Number(hhmm.slice(0, 2)) * 60 + Number(hhmm.slice(3, 5));

/** US5.1 : planning quotidien, salle par salle, filtrable par salle (GET /api/planning). */
export default function PlanningJour() {
  const [date, setDate] = useState(todayIso);
  const [salleId, setSalleId] = useState("");
  const [inclureAnnulees, setInclureAnnulees] = useState(false);
  const [salles, setSalles] = useState([]);
  const [planning, setPlanning] = useState(null);
  const [erreur, setErreur] = useState(null);
  const [version, setVersion] = useState(0);

  async function marquerPresence(id, present) {
    try {
      await api(`/api/reservations/${id}/presence?present=${present}`, { method: "PATCH" });
      setVersion((v) => v + 1);
    } catch (e) {
      setErreur(e.message);
    }
  }

  // Liste des salles pour le filtre (une seule fois)
  useEffect(() => {
    let actif = true;
    api("/api/salles")
      .then((s) => actif && setSalles(s))
      .catch(() => {});
    return () => { actif = false; };
  }, []);

  useEffect(() => {
    let actif = true;
    const q = new URLSearchParams({ date, inclureAnnulees: String(inclureAnnulees) });
    if (salleId) q.set("salleId", salleId);
    api(`/api/planning?${q}`)
      .then((p) => {
        if (!actif) return;
        setPlanning(p);
        setErreur(null);
      })
      .catch((e) => actif && setErreur(e.message));
    return () => { actif = false; };
  }, [date, salleId, inclureAnnulees, version]);

  return (
    <div className="space-y-6">
      <div className={`${card} grid items-end gap-5 md:grid-cols-6`}>
        <div className="flex items-end gap-2 md:col-span-3">
          <button type="button" onClick={() => setDate((d) => decalerJours(d, -1))} className={`${btnSecondary} px-3`} aria-label="Jour précédent">
            <ChevronLeft className="h-4 w-4" aria-hidden="true" />
          </button>
          <Field label="Date" type="date" required value={date} onChange={(e) => e.target.value && setDate(e.target.value)} className="flex-1" />
          <button type="button" onClick={() => setDate((d) => decalerJours(d, 1))} className={`${btnSecondary} px-3`} aria-label="Jour suivant">
            <ChevronRight className="h-4 w-4" aria-hidden="true" />
          </button>
          <button type="button" onClick={() => setDate(todayIso())} className={btnSecondary}>Aujourd&apos;hui</button>
        </div>
        <Field label="Salle" as="select" value={salleId} onChange={(e) => setSalleId(e.target.value)} className="md:col-span-2">
          <option value="">Toutes les salles</option>
          {salles.map((s) => <option key={s.id} value={s.id}>{s.nom}</option>)}
        </Field>
        <label className="flex items-center gap-2 pb-3 text-sm">
          <input type="checkbox" checked={inclureAnnulees} onChange={(e) => setInclureAnnulees(e.target.checked)} className="h-4 w-4 accent-ink" />
          Annulées
        </label>
      </div>

      <Notice notice={erreur && { tone: "error", text: erreur }} />

      {!planning ? (
        <p className="text-sm text-muted">Chargement…</p>
      ) : (
        <>
          <p className="text-lg">
            <span className="font-semibold capitalize">{formatDate(`${planning.date}T12:00:00`)}</span>
            <span className="text-muted"> · {planning.nombreReservations} réservation{planning.nombreReservations > 1 ? "s" : ""} · {planning.nombrePersonnes} personne{planning.nombrePersonnes > 1 ? "s" : ""} attendue{planning.nombrePersonnes > 1 ? "s" : ""}</span>
          </p>
          {planning.salles.length === 0 ? (
            <Empty>Aucune salle à afficher.</Empty>
          ) : (
            <ul className="space-y-4">
              {planning.salles.map((s) => (
                <SalleDuJour
                  key={s.salleId}
                  salle={s}
                  ouverture={planning.ouverture}
                  fermeture={planning.fermeture}
                  onPresence={marquerPresence}
                />
              ))}
            </ul>
          )}
        </>
      )}
    </div>
  );
}

function SalleDuJour({ salle, ouverture, fermeture, onPresence }) {
  const debutJour = minutes(ouverture);
  const amplitude = minutes(fermeture) - debutJour;
  const heures = Array.from({ length: Math.floor(amplitude / 120) + 1 }, (_, i) => debutJour / 60 + i * 2);
  const position = (iso) => ((minutes(formatHeure(iso)) - debutJour) / amplitude) * 100;

  return (
    <li className={card}>
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h3 className="text-lg font-semibold">{salle.salleNom}</h3>
          <p className="text-sm text-muted">{TYPE_SALLE[salle.type]} · {salle.capacite} pers.</p>
        </div>
        <div className="flex gap-2">
          {!salle.active && <Badge tone="muted">Désactivée</Badge>}
          <Badge tone={salle.reservations.length ? "dark" : "neutral"}>
            {salle.reservations.length ? `${salle.reservations.length} réservation${salle.reservations.length > 1 ? "s" : ""}` : "Libre toute la journée"}
          </Badge>
        </div>
      </div>

      {/* Frise de la journée : les blocs sombres sont les créneaux réservés */}
      <div className="mt-5" aria-hidden="true">
        <div className="relative h-8 rounded-full bg-canvas">
          {salle.reservations.filter((r) => r.statut === "CONFIRMEE").map((r) => (
            <div key={r.id} title={`${formatHeure(r.debut)} – ${formatHeure(r.fin)} · ${r.clientNom}`}
              className="absolute inset-y-1 rounded-full bg-ink"
              style={{ left: `${position(r.debut)}%`, width: `calc(${position(r.fin) - position(r.debut)}% - 2px)` }} />
          ))}
        </div>
        <div className="relative mt-1 h-4 text-[11px] text-muted">
          {heures.map((h) => (
            <span key={h} className="absolute -translate-x-1/2" style={{ left: `${((h * 60 - debutJour) / amplitude) * 100}%` }}>
              {String(h).padStart(2, "0")}h
            </span>
          ))}
        </div>
      </div>

      {salle.reservations.length > 0 && (
        <ul className="mt-4 divide-y divide-line">
          {salle.reservations.map((r) => (
            <li key={r.id} className={`flex flex-wrap items-center justify-between gap-3 py-3 text-sm ${r.statut === "ANNULEE" ? "opacity-60" : ""}`}>
              <div className="min-w-0">
                <p className="font-medium">
                  {r.mode === "JOURNEE" ? "Journée" : `${formatHeure(r.debut)} – ${formatHeure(r.fin)}`}
                  <span className="font-normal text-muted"> · n°{r.id}</span>
                </p>
                <p className="text-muted">
                  {r.clientNom} · {r.clientEmail}{r.clientTelephone ? ` · ${r.clientTelephone}` : ""}
                </p>
                <p className="text-muted">{NATURE[r.nature]} · {r.nombrePersonnes} pers. · {formatMontant(r.montant)}</p>
              </div>
              <div className="flex flex-wrap items-center gap-2">
                {r.statut === "ANNULEE" ? (
                  <Badge tone="muted">{STATUT.ANNULEE}</Badge>
                ) : (
                  <>
                    <Badge tone={r.paiement ? "success" : "neutral"}>{r.paiement ? "Payée" : "À payer"}</Badge>
                    <button
                      type="button"
                      onClick={() => onPresence(r.id, true)}
                      className={`rounded-full px-3 py-1 text-xs font-medium border transition ${
                        r.present === true
                          ? "border-black bg-black text-white"
                          : "border-black/15 text-muted hover:border-black hover:text-black"
                      }`}
                    >
                      Présent
                    </button>
                    <button
                      type="button"
                      onClick={() => onPresence(r.id, false)}
                      className={`rounded-full px-3 py-1 text-xs font-medium border transition ${
                        r.present === false
                          ? "border-black bg-black text-white"
                          : "border-black/15 text-muted hover:border-black hover:text-black"
                      }`}
                    >
                      Absent
                    </button>
                  </>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}
    </li>
  );
}
