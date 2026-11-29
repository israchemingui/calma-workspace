import { about } from "@/data/content";
import Reveal from "./Reveal";

/** Texte de confiance, logos partenaires et grille de chiffres 2x2. */
export default function About() {
  return (
    <section id="apropos" className="mx-auto grid max-w-7xl gap-14 px-5 py-24 md:px-8 lg:grid-cols-2 lg:py-32">
      <Reveal>
        <h2 className="text-3xl font-medium tracking-tight md:text-5xl">{about.heading}</h2>
        <p className="mt-6 max-w-lg text-muted">{about.text}</p>
        <ul className="mt-12 flex flex-wrap items-center gap-x-10 gap-y-4" aria-label="Partenaires">
          {about.partners.map((p) => (
            <li key={p} className="text-lg font-semibold uppercase tracking-widest text-ink/35 grayscale">
              {p}
            </li>
          ))}
        </ul>
      </Reveal>

      <Reveal delay={150}>
        <dl className="grid grid-cols-2 gap-4">
          {about.stats.map((s) => (
            <div key={s.label} className="flex aspect-square flex-col justify-between rounded-3xl bg-white p-6 md:p-8">
              <dt className="order-2 text-sm text-muted">{s.label}</dt>
              <dd className="order-1 text-5xl font-medium tracking-tight md:text-6xl">{s.value}</dd>
            </div>
          ))}
        </dl>
      </Reveal>
    </section>
  );
}
