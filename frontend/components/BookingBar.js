"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { CalendarDays, LayoutGrid, Minus, Plus, Users } from "lucide-react";
import Popover from "./Popover";
import { booking } from "@/data/content";
import { getSession } from "@/lib/session";

const pad = (n) => String(n).padStart(2, "0");
const today = () => {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
};

/** Créneaux proposés toutes les 30 minutes pendant les heures d'ouverture. */
const HOURS = [];
for (let h = booking.openingHour; h <= booking.closingHour; h++) {
  HOURS.push(`${pad(h)}:00`);
  if (h < booking.closingHour) HOURS.push(`${pad(h)}:30`);
}

const formatDate = (iso) =>
  new Date(`${iso}T00:00`).toLocaleDateString("fr-FR", { weekday: "short", day: "numeric", month: "short" });

/** Champ date rendu seulement quand le panneau est ouvert (donc dans le navigateur). */
function DateInput({ value, onChange }) {
  const min = today();
  return (
    <input
      type="date"
      value={value || min}
      min={min}
      onChange={(e) => onChange(e.target.value)}
      className="mt-1.5 w-full rounded-full border border-line px-4 py-2.5 text-sm text-ink"
    />
  );
}

/**
 * Barre de réservation : date et créneau, nombre de personnes, type de salle.
 * « Réserver » ouvre l'espace client avec la recherche pré-remplie
 * (ou la page de connexion si l'utilisateur n'est pas connecté).
 */
export default function BookingBar() {
  const router = useRouter();
  // Vide = aujourd'hui. La date du jour n'est lue que dans le navigateur
  // (jamais pendant le pré-rendu, sinon elle serait figée à la date du build).
  const [date, setDate] = useState("");
  const [fullDay, setFullDay] = useState(false);
  const [start, setStart] = useState("10:00");
  const [end, setEnd] = useState("12:00");
  const [visitors, setVisitors] = useState(1);
  const [roomType, setRoomType] = useState(booking.roomTypes[0]);

  const dateLabel = `${date ? formatDate(date) : "Aujourd'hui"} · ${fullDay ? "Journée" : `${start}–${end}`}`;

  function submit(e) {
    e.preventDefault();
    const params = new URLSearchParams({ date: date || today(), nombrePersonnes: String(visitors), type: roomType.value, nature: roomType.nature });
    if (!fullDay) {
      params.set("heureDebut", start);
      params.set("heureFin", end);
    }
    const target = `/espace?${params}`;
    router.push(getSession() ? target : `/connexion?next=${encodeURIComponent(target)}`);
  }

  return (
    <form
      onSubmit={submit}
      className="flex flex-col gap-1 rounded-3xl bg-white p-2 text-ink shadow-xl ring-1 ring-black/5 md:flex-row md:items-center md:rounded-full"
      aria-label="Rechercher une salle"
    >
      <Popover icon={CalendarDays} label="Date et créneau" value={dateLabel}>
        <div className="space-y-4">
          <label className="block text-xs font-medium uppercase tracking-wide text-muted">
            Date
            <DateInput value={date} onChange={setDate} />
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={fullDay} onChange={(e) => setFullDay(e.target.checked)} className="h-4 w-4 accent-ink" />
            Toute la journée ({pad(booking.openingHour)}:00 – {pad(booking.closingHour)}:00)
          </label>
          {!fullDay && (
            <div className="grid grid-cols-2 gap-3">
              {[
                ["Début", start, setStart, HOURS.slice(0, -2)],
                ["Fin", end, setEnd, HOURS.slice(2)],
              ].map(([lbl, val, set, opts]) => (
                <label key={lbl} className="block text-xs font-medium uppercase tracking-wide text-muted">
                  {lbl}
                  <select
                    value={val}
                    onChange={(e) => set(e.target.value)}
                    className="mt-1.5 w-full rounded-full border border-line bg-white px-4 py-2.5 text-sm text-ink"
                  >
                    {opts.map((h) => (
                      <option key={h}>{h}</option>
                    ))}
                  </select>
                </label>
              ))}
            </div>
          )}
        </div>
      </Popover>

      <span className="mx-1 hidden h-8 w-px bg-line md:block" aria-hidden="true" />

      <Popover icon={Users} label="Personnes" value={`${visitors} ${visitors > 1 ? "personnes" : "personne"}`}>
        <div className="flex items-center justify-between">
          <span className="text-sm">Nombre de personnes</span>
          <div className="flex items-center gap-3">
            <button
              type="button"
              aria-label="Retirer une personne"
              onClick={() => setVisitors((v) => Math.max(1, v - 1))}
              className="grid h-9 w-9 place-items-center rounded-full border border-line hover:border-ink"
            >
              <Minus className="h-4 w-4" />
            </button>
            <span className="w-6 text-center font-medium" aria-live="polite">{visitors}</span>
            <button
              type="button"
              aria-label="Ajouter une personne"
              onClick={() => setVisitors((v) => Math.min(booking.maxVisitors, v + 1))}
              className="grid h-9 w-9 place-items-center rounded-full border border-line hover:border-ink"
            >
              <Plus className="h-4 w-4" />
            </button>
          </div>
        </div>
      </Popover>

      <span className="mx-1 hidden h-8 w-px bg-line md:block" aria-hidden="true" />

      <Popover icon={LayoutGrid} label="Type de salle" value={roomType.label}>
        {(close) => (
          <ul role="listbox" aria-label="Type de salle" className="space-y-1">
            {booking.roomTypes.map((t) => (
              <li key={t.value}>
                <button
                  type="button"
                  role="option"
                  aria-selected={t.value === roomType.value}
                  onClick={() => {
                    setRoomType(t);
                    close();
                  }}
                  className={`w-full rounded-full px-4 py-2.5 text-left text-sm transition ${
                    t.value === roomType.value ? "bg-ink text-white" : "hover:bg-canvas"
                  }`}
                >
                  {t.label}
                </button>
              </li>
            ))}
          </ul>
        )}
      </Popover>

      <button type="submit" className="m-1 rounded-full bg-ink px-8 py-4 text-sm font-medium text-white transition hover:bg-black md:py-3.5">
        Réserver
      </button>
    </form>
  );
}
