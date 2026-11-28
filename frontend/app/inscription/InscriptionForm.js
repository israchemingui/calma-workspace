"use client";

import Link from "next/link";
import { useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { api } from "@/lib/api";
import { saveSession } from "@/lib/session";
import { TYPE_PROFIL } from "@/lib/labels";
import { btnPrimary } from "@/lib/styles";
import { Field, Notice } from "@/components/app/ui";

const VIDE = {
  prenom: "", nom: "", email: "", motDePasse: "", telephone: "",
  typeProfil: "ETUDIANT", dateNaissance: "", etablissement: "",
};

export default function InscriptionForm() {
  const router = useRouter();
  const next = useSearchParams().get("next");
  const [form, setForm] = useState(VIDE);
  const [notice, setNotice] = useState(null);
  const [loading, setLoading] = useState(false);

  const set = (champ) => (e) => setForm((f) => ({ ...f, [champ]: e.target.value }));

  async function submit(e) {
    e.preventDefault();
    setLoading(true);
    setNotice(null);
    try {
      const body = { ...form, dateNaissance: form.dateNaissance || null, telephone: form.telephone || null, etablissement: form.etablissement || null };
      await api("/api/auth/inscription", { method: "POST", body, auth: false });
      // Connexion automatique après l'inscription
      saveSession(await api("/api/auth/connexion", { method: "POST", body: { email: form.email, motDePasse: form.motDePasse }, auth: false }));
      router.push(next && next.startsWith("/") && !next.startsWith("//") ? next : "/espace");
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
      setLoading(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <Notice notice={notice} />
      <div className="grid gap-5 sm:grid-cols-2">
        <Field label="Prénom" required autoComplete="given-name" value={form.prenom} onChange={set("prenom")} />
        <Field label="Nom" required autoComplete="family-name" value={form.nom} onChange={set("nom")} />
      </div>
      <Field label="Email" type="email" required autoComplete="email" value={form.email} onChange={set("email")} />
      <Field label="Mot de passe (8 caractères min.)" type="password" required minLength={8} autoComplete="new-password"
        value={form.motDePasse} onChange={set("motDePasse")} />
      <Field label="Profil" as="select" value={form.typeProfil} onChange={set("typeProfil")}>
        {Object.entries(TYPE_PROFIL).map(([v, l]) => (
          <option key={v} value={v}>{l}</option>
        ))}
      </Field>
      <div className="grid gap-5 sm:grid-cols-2">
        <Field label="Date de naissance" type="date" value={form.dateNaissance} onChange={set("dateNaissance")} />
        <Field label="Téléphone" type="tel" autoComplete="tel" value={form.telephone} onChange={set("telephone")} />
      </div>
      <Field label="Établissement / entreprise" value={form.etablissement} onChange={set("etablissement")} />
      <button type="submit" disabled={loading} className={`${btnPrimary} w-full py-3.5`}>
        {loading ? "Création…" : "Créer mon compte"}
      </button>
      <p className="text-center text-sm text-muted">
        Déjà inscrit ?{" "}
        <Link href="/connexion" className="font-medium text-ink underline underline-offset-4">Se connecter</Link>
      </p>
    </form>
  );
}
