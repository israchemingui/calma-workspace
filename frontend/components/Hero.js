import Image from "next/image";
import { hero } from "@/data/content";
import BookingBar from "./BookingBar";

/** Grand visuel d'accueil avec titre géant et barre de réservation flottante. */
export default function Hero() {
  return (
    <section className="relative">
      <div className="relative flex min-h-[640px] flex-col justify-end overflow-hidden rounded-b-[2.5rem] text-white md:h-[100svh] md:max-h-[920px]">
        <Image
          src={hero.image}
          alt={hero.imageAlt}
          fill
          preload
          sizes="100vw"
          className="object-cover"
        />
        {/* Voile sombre pour garantir la lisibilité du texte blanc */}
        <div className="absolute inset-0 bg-gradient-to-b from-black/50 via-black/35 to-black/70" aria-hidden="true" />

        <div className="relative mx-auto w-full max-w-7xl px-5 pb-28 pt-32 md:px-8 md:pb-32">
          <h1 className="text-[22vw] font-semibold uppercase leading-[0.8] tracking-[-0.04em] md:text-[17vw] xl:text-[15rem]">
            {hero.headline}
          </h1>
          <div className="mt-8 grid gap-4 md:grid-cols-2 md:items-end">
            <p className="max-w-sm text-lg font-medium md:text-xl">{hero.tagline}</p>
            <p className="max-w-md text-sm text-white/80 md:justify-self-end md:text-right md:text-base">
              {hero.description}
            </p>
          </div>
        </div>
      </div>

      {/* Barre de réservation qui chevauche le bas du hero */}
      <div className="relative z-20 mx-auto -mt-14 max-w-5xl px-5 md:px-8">
        <BookingBar />
      </div>
    </section>
  );
}
