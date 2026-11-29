import Image from "next/image";
import { portfolio } from "@/data/content";
import { btnOutline, zoomImage } from "@/lib/styles";
import Reveal from "./Reveal";

/*
 * Grille « bento » : une colonne sur mobile, deux sur tablette, quatre sur grand écran.
 * Chaque entrée précise sa taille sur grand écran.
 */
const LAYOUT = [
  "lg:col-span-2 lg:row-span-2", // grande image
  "lg:col-span-1 lg:row-span-1",
  "lg:col-span-1 lg:row-span-2", // image haute
  "lg:col-span-1 lg:row-span-1",
  "lg:col-span-2 lg:row-span-1", // image large
];

function Tile({ item, className }) {
  return (
    <figure className={`group relative min-h-64 overflow-hidden rounded-3xl bg-line ${className}`}>
      <Image src={item.image} alt={item.alt} fill sizes="(min-width:1024px) 50vw, (min-width:640px) 50vw, 100vw" className={zoomImage} />
      <div className="absolute inset-0 bg-gradient-to-t from-black/50 via-transparent" aria-hidden="true" />
      <figcaption className="absolute bottom-5 left-5 text-sm font-medium text-white underline decoration-white/60 underline-offset-4">
        {item.caption}
      </figcaption>
    </figure>
  );
}

export default function Portfolio() {
  const [first, ...rest] = portfolio.items;
  return (
    <Reveal as="section" className="mx-auto max-w-7xl px-5 py-24 md:px-8" aria-labelledby="portfolio-titre">
      <div className="grid gap-4 sm:grid-cols-2 lg:auto-rows-[260px] lg:grid-cols-4">
        {/* Cellule texte en haut à gauche */}
        <div className="flex flex-col justify-between gap-6 rounded-3xl p-2 sm:col-span-2 lg:col-span-2 lg:row-span-1">
          <div>
            <h2 id="portfolio-titre" className="text-3xl font-medium tracking-tight md:text-5xl">
              {portfolio.heading}
            </h2>
            <p className="mt-4 max-w-md text-muted">{portfolio.text}</p>
          </div>
          <a href="#espaces" className={`${btnOutline} self-start`}>
            {portfolio.cta}
          </a>
        </div>
        <Tile item={first} className={LAYOUT[0]} />
        {rest.map((item, i) => (
          <Tile key={item.caption} item={item} className={LAYOUT[i + 1]} />
        ))}
      </div>
    </Reveal>
  );
}
