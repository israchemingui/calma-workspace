"use client";

import { useEffect, useId, useRef, useState } from "react";
import { ChevronDown } from "lucide-react";

/**
 * Déclencheur pilule + panneau flottant (utilisé par la barre de réservation).
 * Se ferme au clic extérieur et avec la touche Échap.
 */
export default function Popover({ icon: Icon, label, value, children, panelClassName = "" }) {
  const [open, setOpen] = useState(false);
  const ref = useRef(null);
  const panelId = useId();

  useEffect(() => {
    if (!open) return;
    const onClick = (e) => ref.current && !ref.current.contains(e.target) && setOpen(false);
    const onKey = (e) => e.key === "Escape" && setOpen(false);
    document.addEventListener("mousedown", onClick);
    document.addEventListener("keydown", onKey);
    return () => {
      document.removeEventListener("mousedown", onClick);
      document.removeEventListener("keydown", onKey);
    };
  }, [open]);

  return (
    <div ref={ref} className="relative min-w-0 flex-1">
      <button
        type="button"
        onClick={() => setOpen((o) => !o)}
        aria-expanded={open}
        aria-controls={panelId}
        aria-haspopup="dialog"
        className="flex w-full items-center gap-3 rounded-full px-4 py-2.5 text-left transition hover:bg-canvas"
      >
        {Icon && (
          <span className="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-canvas">
            <Icon className="h-4 w-4" aria-hidden="true" />
          </span>
        )}
        <span className="min-w-0 flex-1">
          <span className="block text-[11px] uppercase tracking-wide text-muted">{label}</span>
          <span className="block truncate text-sm font-medium">{value}</span>
        </span>
        <ChevronDown className={`h-4 w-4 shrink-0 transition ${open ? "rotate-180" : ""}`} aria-hidden="true" />
      </button>
      {open && (
        <div
          id={panelId}
          role="dialog"
          aria-label={label}
          className={`absolute left-0 top-full z-30 mt-3 w-full min-w-64 rounded-3xl bg-white p-4 text-ink shadow-xl ring-1 ring-black/5 ${panelClassName}`}
        >
          {typeof children === "function" ? children(() => setOpen(false)) : children}
        </div>
      )}
    </div>
  );
}
