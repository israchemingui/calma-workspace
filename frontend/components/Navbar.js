"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { Menu, X } from "lucide-react";
import { brand, navLinks } from "@/data/content";

/**
 * Barre de navigation : transparente sur le hero, opaque et floutée après défilement.
 * Menu hamburger sous 768 px.
 */
export default function Navbar() {
  const [scrolled, setScrolled] = useState(false);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 40);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  const solid = scrolled || open;

  return (
    <header
      className={`fixed inset-x-0 top-0 z-50 transition-colors duration-300 ${
        solid ? "bg-white/80 text-ink shadow-sm backdrop-blur-md" : "bg-transparent text-white"
      }`}
    >
      <nav className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 md:px-8" aria-label="Navigation principale">
        <Link href="/" className="text-xl font-semibold tracking-tight">
          {brand.name}
          <span className={solid ? "text-muted" : "text-white/70"}> WorkSpace</span>
        </Link>

        <ul className="hidden items-center gap-8 text-sm md:flex">
          {navLinks.map((l) => (
            <li key={l.href}>
              <a href={l.href} className="opacity-80 transition hover:opacity-100">
                {l.label}
              </a>
            </li>
          ))}
          <li>
            <Link
              href="/connexion"
              className={`rounded-full px-5 py-2 font-medium transition ${
                solid ? "bg-ink text-white hover:bg-black" : "bg-white text-ink hover:bg-canvas"
              }`}
            >
              Mon espace
            </Link>
          </li>
        </ul>

        <button
          type="button"
          className="grid h-10 w-10 place-items-center rounded-full md:hidden"
          aria-label={open ? "Fermer le menu" : "Ouvrir le menu"}
          aria-expanded={open}
          aria-controls="menu-mobile"
          onClick={() => setOpen((o) => !o)}
        >
          {open ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </nav>

      {open && (
        <ul id="menu-mobile" className="space-y-1 px-5 pb-6 md:hidden">
          {navLinks.map((l) => (
            <li key={l.href}>
              <a href={l.href} onClick={() => setOpen(false)} className="block rounded-2xl px-4 py-3 text-base hover:bg-canvas">
                {l.label}
              </a>
            </li>
          ))}
          <li className="pt-2">
            <Link href="/connexion" className="block rounded-full bg-ink px-4 py-3 text-center font-medium text-white">
              Mon espace
            </Link>
          </li>
        </ul>
      )}
    </header>
  );
}
