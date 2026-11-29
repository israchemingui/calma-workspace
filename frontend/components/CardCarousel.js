"use client";

import Image from "next/image";
import Link from "next/link";
import { useRef, useState } from "react";
import { locations } from "@/data/content";
import { btnPrimary, zoomImage } from "@/lib/styles";
import Reveal from "./Reveal";

/**
 * Carrousel horizontal à défilement aimanté : la carte suivante dépasse à droite.
 * Une fine barre indique la position de défilement.
 */
export default function CardCarousel() {
  const trackRef = useRef(null);
  const [progress, setProgress] = useState(0);

  function onScroll() {
    const el = trackRef.current;
    const max = el.scrollWidth - el.clientWidth;
    setProgress(max > 0 ? el.scrollLeft / max : 0);
  }

  return (
    <Reveal as="section" id="espaces" className="py-12 md:py-20" aria-labelledby="espaces-titre">
      <div className="mx-auto max-w-7xl px-5 md:px-8">
        <h2 id="espaces-titre" className="mb-8 text-3xl font-medium tracking-tight md:text-5xl">
          {locations.heading}
        </h2>
      </div>

      <div
        ref={trackRef}
        onScroll={onScroll}
        tabIndex={0}
        aria-label="Liste des espaces, faire défiler horizontalement"
        className="no-scrollbar flex snap-x snap-mandatory gap-5 overflow-x-auto scroll-px-5 px-5 pb-2 md:scroll-px-8 md:px-8 xl:px-[max(2rem,calc((100vw-80rem)/2+2rem))]"
      >
        {locations.items.map((item) => (
          <article key={item.title} className="group w-[82%] shrink-0 snap-start sm:w-[55%] lg:w-[38%]">
            <div className="relative aspect-[4/5] overflow-hidden rounded-3xl bg-line">
              <Image src={item.image} alt={item.alt} fill sizes="(min-width:1024px) 38vw, (min-width:640px) 55vw, 82vw" className={zoomImage} />
            </div>
            <h3 className="mt-4 text-xl font-semibold">{item.title}</h3>
            <p className="mt-1 text-sm text-muted">{item.subtitle}</p>
          </article>
        ))}
      </div>

      <div className="mx-auto max-w-7xl px-5 md:px-8">
        <div className="mt-8 h-0.5 w-full overflow-hidden rounded-full bg-line" aria-hidden="true">
          <div
            className="h-full rounded-full bg-ink transition-[width] duration-150"
            style={{ width: `${Math.max(15, progress * 100)}%` }}
          />
        </div>
        <div className="mt-10 flex justify-center">
          <Link href="/connexion" className={btnPrimary}>
            {locations.cta}
          </Link>
        </div>
      </div>
    </Reveal>
  );
}
