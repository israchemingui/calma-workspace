/* Classes Tailwind partagées : boutons pilule, champs, cartes. */

export const btnPrimary =
  "inline-flex items-center justify-center gap-2 rounded-full bg-ink px-6 py-3 text-sm font-medium text-white transition hover:bg-black disabled:cursor-not-allowed disabled:opacity-50";

export const btnSecondary =
  "inline-flex items-center justify-center gap-2 rounded-full border border-line bg-white px-6 py-3 text-sm font-medium text-ink transition hover:border-ink disabled:cursor-not-allowed disabled:opacity-50";

export const btnLight =
  "inline-flex items-center justify-center gap-2 rounded-full bg-white px-6 py-3 text-sm font-medium text-ink transition hover:bg-canvas";

export const btnOutline =
  "inline-flex items-center justify-center gap-2 rounded-full border border-ink px-6 py-3 text-sm font-medium text-ink transition hover:bg-ink hover:text-white";

export const input =
  "w-full rounded-full border border-line bg-white px-5 py-3 text-sm text-ink placeholder:text-muted/70 focus:border-ink focus:outline-none";

export const label = "mb-1.5 block px-2 text-xs font-medium uppercase tracking-wide text-muted";

export const card = "rounded-3xl bg-white p-6 shadow-[0_1px_2px_rgba(0,0,0,0.04)]";

/** Image arrondie avec léger zoom au survol (le parent doit avoir la classe "group"). */
export const zoomImage = "object-cover transition-transform duration-500 ease-out group-hover:scale-105";
