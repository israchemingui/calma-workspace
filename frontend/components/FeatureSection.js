import Image from "next/image";
import Link from "next/link";
import { CalendarCheck, Users, Wifi } from "lucide-react";
import { feature } from "@/data/content";
import { btnLight, zoomImage } from "@/lib/styles";
import Reveal from "./Reveal";

const ICONS = { CalendarCheck, Users, Wifi };

/** Section sombre pleine largeur : texte à gauche, image avec cartes superposées à droite. */
export default function FeatureSection() {
  return (
    <section id="atouts" className="bg-ink-soft text-white">
      <div className="mx-auto grid max-w-7xl gap-14 px-5 py-24 md:px-8 lg:grid-cols-2 lg:items-center lg:py-32">
        <Reveal>
          <p className="text-sm uppercase tracking-widest text-white/60">{feature.label}</p>
          <h2 className="mt-4 text-3xl font-medium tracking-tight md:text-5xl">{feature.heading}</h2>
          <p className="mt-6 max-w-md text-white/70">{feature.text}</p>
          <Link href="/connexion" className={`${btnLight} mt-8`}>
            {feature.cta}
          </Link>
        </Reveal>

        <Reveal delay={150} className="relative pb-48 sm:pb-0">
          <div className="group relative aspect-[4/5] overflow-hidden rounded-3xl sm:aspect-[5/6]">
            <Image src={feature.image} alt={feature.imageAlt} fill sizes="(min-width:1024px) 50vw, 100vw" className={zoomImage} />
          </div>
          {/* Cartes qui débordent sur le bord inférieur gauche de l'image */}
          <ul className="absolute inset-x-4 bottom-0 space-y-3 sm:inset-x-auto sm:-left-6 sm:bottom-8 sm:w-80 lg:-left-12">
            {feature.cards.map((c) => {
              const Icon = ICONS[c.icon];
              return (
                <li key={c.title} className="flex items-center gap-4 rounded-3xl bg-white p-4 text-ink shadow-lg">
                  <span className="grid h-11 w-11 shrink-0 place-items-center rounded-full bg-canvas">
                    <Icon className="h-5 w-5" aria-hidden="true" />
                  </span>
                  <span>
                    <span className="block font-semibold">{c.title}</span>
                    <span className="block text-sm text-muted">{c.text}</span>
                  </span>
                </li>
              );
            })}
          </ul>
        </Reveal>
      </div>
    </section>
  );
}
