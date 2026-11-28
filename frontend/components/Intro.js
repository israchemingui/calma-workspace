import { intro } from "@/data/content";
import Reveal from "./Reveal";

/** Deux colonnes : petit libellé à gauche, grande déclaration à droite. */
export default function Intro() {
  return (
    <Reveal as="section" className="mx-auto grid max-w-7xl gap-6 px-5 py-24 md:grid-cols-[1fr_2fr] md:px-8 md:py-32">
      <p className="text-sm text-muted">{intro.label}</p>
      <p className="text-2xl font-medium leading-snug tracking-tight md:text-4xl md:leading-tight">{intro.statement}</p>
    </Reveal>
  );
}
