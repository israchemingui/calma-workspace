"use client";

import { useEffect, useRef, useState } from "react";
import { stats } from "@/data/content";

/** Nombre qui s'anime de 0 à sa valeur lorsqu'il devient visible. */
function CountUp({ value, suffix }) {
  const ref = useRef(null);
  const [current, setCurrent] = useState(0);

  useEffect(() => {
    const el = ref.current;
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let frame;
    const observer = new IntersectionObserver(([entry]) => {
      if (!entry.isIntersecting) return;
      observer.disconnect();
      if (reduce) {
        setCurrent(value);
        return;
      }
      const startTime = performance.now();
      const tick = (now) => {
        const t = Math.min(1, (now - startTime) / 1600);
        setCurrent(Math.round(value * (1 - Math.pow(1 - t, 3)))); // ease-out
        if (t < 1) frame = requestAnimationFrame(tick);
      };
      frame = requestAnimationFrame(tick);
    }, { threshold: 0.4 });
    observer.observe(el);
    return () => {
      observer.disconnect();
      cancelAnimationFrame(frame);
    };
  }, [value]);

  return (
    <span ref={ref} className="tabular-nums">
      {current.toLocaleString("fr-FR")}
      {suffix}
    </span>
  );
}

/** Rangée de grands chiffres clés. */
export default function Stats() {
  return (
    <section className="mx-auto max-w-7xl px-5 py-20 md:px-8" aria-label="Chiffres clés">
      <dl className="grid grid-cols-2 gap-y-12 border-t border-line pt-12 lg:grid-cols-4">
        {stats.map((s) => (
          <div key={s.label} className="px-2">
            <dt className="sr-only">{s.label}</dt>
            <dd className="text-5xl font-medium tracking-tight md:text-6xl">
              <CountUp value={s.value} suffix={s.suffix} />
            </dd>
            <dd className="mt-2 text-sm text-muted">{s.label}</dd>
          </div>
        ))}
      </dl>
    </section>
  );
}
