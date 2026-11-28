"use client";

import Link from "next/link";
import { useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { api } from "@/lib/api";
import { homeFor, saveSession } from "@/lib/session";
import { btnPrimary } from "@/lib/styles";
import { Field, Notice } from "@/components/app/ui";

export default function ConnexionForm() {
  const router = useRouter();
  const next = useSearchParams().get("next");
  const [email, setEmail] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [notice, setNotice] = useState(null);
  const [loading, setLoading] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setLoading(true);
    setNotice(null);
    try {
      const reponse = await api("/api/auth/connexion", { method: "POST", body: { email, motDePasse }, auth: false });
      saveSession(reponse);
      // On ne suit "next" que pour un chemin interne au site
      const destination = next && next.startsWith("/") && !next.startsWith("//") ? next : homeFor(reponse.utilisateur.role);
      router.push(destination);
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
      setLoading(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <Notice notice={notice} />
      <Field label="Email" type="email" autoComplete="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
      <Field label="Mot de passe" type="password" autoComplete="current-password" required value={motDePasse}
        onChange={(e) => setMotDePasse(e.target.value)} />
      <button type="submit" disabled={loading} className={`${btnPrimary} w-full py-3.5`}>
        {loading ? "Connexion…" : "Se connecter"}
      </button>
      <p className="text-center text-sm text-muted">
        Pas encore de compte ?{" "}
        <Link href={`/inscription${next ? `?next=${encodeURIComponent(next)}` : ""}`} className="font-medium text-ink underline underline-offset-4">
          Créer un compte
        </Link>
      </p>
      <p className="rounded-3xl bg-white px-5 py-4 text-xs text-muted">
        Compte gérant de démonstration : <strong className="text-ink">gerant@calma.tn</strong> /{" "}
        <strong className="text-ink">Gerant123!</strong>
      </p>
    </form>
  );
}
