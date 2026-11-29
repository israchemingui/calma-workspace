import Link from "next/link";
import { cta } from "@/data/content";
import { btnPrimary } from "@/lib/styles";
import Reveal from "./Reveal";

/** Bandeau de conclusion. */
export default function CTA() {
  return (
    <section className="mx-auto max-w-7xl px-5 pb-24 md:px-8">
      <Reveal className="rounded-[2.5rem] bg-white px-6 py-20 text-center md:px-16 md:py-28">
        <h2 className="mx-auto max-w-3xl text-4xl font-medium tracking-tight md:text-6xl">{cta.heading}</h2>
        <p className="mx-auto mt-6 max-w-md text-muted">{cta.text}</p>
        <Link href="/inscription" className={`${btnPrimary} mt-10 px-8 py-4`}>
          {cta.button}
        </Link>
      </Reveal>
    </section>
  );
}
