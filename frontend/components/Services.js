"use client";

import Image from "next/image";
import { useRef } from "react";
import { ArrowLeft, ArrowRight } from "lucide-react";
import { services } from "@/data/content";
import { zoomImage } from "@/lib/styles";
import Reveal from "./Reveal";

/** Formules numérotées 01–04, défilables avec les flèches. */
export default function Services() {
  const rowRef = useRef(null);

  function scroll(direction) {
    const row = rowRef.current;
    const card = row.querySelector("article");
    row.scrollBy({ left: direction * (card ? card.offsetWidth + 20 : 300), behavior: "smooth" });
  }

  return (
    <Reveal as="section" id="services" className="mx-auto max-w-7xl px-5 py-24 md:px-8 md:py-32" aria-labelledby="services-titre">
      <div className="mb-10 flex items-end justify-between gap-4">
        <h2 id="services-titre" className="text-3xl font-medium tracking-tight md:text-5xl">
          {services.heading}
        </h2>
        <div className="flex gap-2">
          <button type="button" onClick={() => scroll(-1)} aria-label="Formule précédente"
            className="grid h-12 w-12 place-items-center rounded-full border border-line bg-white transition hover:border-ink">
            <ArrowLeft className="h-5 w-5" />
          </button>
          <button type="button" onClick={() => scroll(1)} aria-label="Formule suivante"
            className="grid h-12 w-12 place-items-center rounded-full bg-ink text-white transition hover:bg-black">
            <ArrowRight className="h-5 w-5" />
          </button>
        </div>
      </div>

      <div ref={rowRef} className="no-scrollbar -mx-5 flex snap-x snap-mandatory gap-5 overflow-x-auto scroll-px-5 px-5 md:mx-0 md:px-0">
        {services.items.map((s) => (
          <article key={s.number} className="group w-[78%] shrink-0 snap-start sm:w-[45%] lg:w-[calc(25%-15px)]">
            <div className="relative aspect-[3/4] overflow-hidden rounded-3xl bg-line">
              <Image src={s.image} alt={s.alt} fill sizes="(min-width:1024px) 25vw, (min-width:640px) 45vw, 78vw" className={zoomImage} />
              <span className="absolute left-4 top-4 rounded-full bg-white/90 px-3 py-1 text-sm font-semibold backdrop-blur">
                {s.number}
              </span>
            </div>
            <h3 className="mt-4 text-lg font-semibold">{s.title}</h3>
            <p className="mt-1 text-sm text-muted">{s.text}</p>
          </article>
        ))}
      </div>
    </Reveal>
  );
}
