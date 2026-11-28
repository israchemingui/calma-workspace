"use client";

import Link from "next/link";
import { use, useEffect, useState } from "react";
import { browser } from "react-dom";
import { useRouter } from "next/navigation";
import { LogOut } from "lucide-react";
import { clearSession, getSession } from "@/lib/session";
import { ROLE } from "@/lib/labels";

/**
 * Cadre des pages connectées. Lit la session dans le localStorage (donc rendu
 * uniquement dans le navigateur : à placer dans un <Suspense>) et redirige vers
 * la connexion si besoin. Les enfants reçoivent la session.
 */
export default function AppShell({ children, title }) {
  use(browser("La session est stockée dans le localStorage."));
  const router = useRouter();
  const [session] = useState(getSession);

  useEffect(() => {
    if (!session) {
      const next = window.location.pathname + window.location.search;
      router.replace(`/connexion?next=${encodeURIComponent(next)}`);
    }
  }, [session, router]);

  if (!session) return <ShellFallback />;

  const { utilisateur } = session;
  function logout() {
    clearSession();
    router.push("/");
  }

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-40 bg-canvas/80 backdrop-blur-md">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-5 py-4 md:px-8">
          <Link href="/" className="text-xl font-semibold tracking-tight">
            Calma <span className="text-muted">WorkSpace</span>
          </Link>
          <div className="flex items-center gap-3">
            <span className="hidden text-right text-sm sm:block">
              <span className="block font-medium">
                {utilisateur.prenom} {utilisateur.nom}
              </span>
              <span className="block text-xs text-muted">{ROLE[utilisateur.role]}</span>
            </span>
            <button
              type="button"
              onClick={logout}
              className="inline-flex items-center gap-2 rounded-full border border-line bg-white px-4 py-2 text-sm transition hover:border-ink"
            >
              <LogOut className="h-4 w-4" aria-hidden="true" />
              <span className="hidden sm:inline">Déconnexion</span>
              <span className="sr-only sm:hidden">Déconnexion</span>
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl space-y-6 px-5 pb-24 pt-6 md:px-8">
        <h1 className="text-3xl font-medium tracking-tight md:text-5xl">{title}</h1>
        {children(session)}
      </main>
    </div>
  );
}

export function ShellFallback() {
  return (
    <div className="grid min-h-screen place-items-center text-sm text-muted" role="status">
      Chargement…
    </div>
  );
}
