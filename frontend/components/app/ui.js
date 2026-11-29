"use client";

/* Petits composants d'interface partagés par les pages connectées. */

import { input, label as labelClass } from "@/lib/styles";

export function Field({ label, as = "input", className = "", error, children, ...props }) {
  const Tag = as;
  const baseCls = as === "textarea" ? input.replace("rounded-full", "rounded-3xl") : input;
  const cls = error ? `${baseCls} border-red-400 focus:border-red-600` : baseCls;
  return (
    <label className={`block ${className}`}>
      <span className={labelClass}>{label}</span>
      <Tag className={cls} aria-invalid={error ? "true" : undefined} {...props}>
        {children}
      </Tag>
      {error && (
        <span role="alert" className="mt-1.5 block text-xs font-medium text-red-600">
          {error}
        </span>
      )}
    </label>
  );
}

export function Tabs({ tabs, value, onChange }) {
  return (
    <div role="tablist" className="no-scrollbar flex gap-2 overflow-x-auto rounded-full bg-white p-1.5">
      {tabs.map((t) => (
        <button
          key={t.value}
          role="tab"
          type="button"
          aria-selected={value === t.value}
          onClick={() => onChange(t.value)}
          className={`whitespace-nowrap rounded-full px-5 py-2.5 text-sm font-medium transition ${
            value === t.value ? "bg-ink text-white" : "text-muted hover:text-ink"
          }`}
        >
          {t.label}
        </button>
      ))}
    </div>
  );
}

const TONES = {
  success: "bg-emerald-50 text-emerald-900 ring-emerald-200",
  error: "bg-red-50 text-red-900 ring-red-200",
  info: "bg-white text-ink ring-line",
};

/** Message de retour (succès / erreur) ; role="status" pour les lecteurs d'écran. */
export function Notice({ notice, onClose }) {
  if (!notice) return null;
  return (
    <div role="status" className={`flex items-start justify-between gap-4 rounded-3xl px-5 py-4 text-sm ring-1 ${TONES[notice.tone]}`}>
      <p>{notice.text}</p>
      {onClose && (
        <button type="button" onClick={onClose} aria-label="Fermer le message" className="text-lg leading-none opacity-60 hover:opacity-100">
          ×
        </button>
      )}
    </div>
  );
}

export function Badge({ children, tone = "neutral" }) {
  const tones = {
    neutral: "bg-canvas text-ink",
    dark: "bg-ink text-white",
    success: "bg-emerald-100 text-emerald-900",
    muted: "bg-line text-muted",
  };
  return <span className={`inline-flex rounded-full px-3 py-1 text-xs font-medium ${tones[tone]}`}>{children}</span>;
}

export function Empty({ children }) {
  return <p className="rounded-3xl border border-dashed border-line px-6 py-10 text-center text-sm text-muted">{children}</p>;
}
