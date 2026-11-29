"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { Eye, EyeOff } from "lucide-react";
import { api } from "@/lib/api";
import { getSession, homeFor, saveSession } from "@/lib/session";
import { btnPrimary, input as inputClass, label as labelClass } from "@/lib/styles";
import { Field, Notice } from "@/components/app/ui";

export default function ConnexionForm() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const next = searchParams.get("next");
  const registered = searchParams.get("registered") === "1";

  const [email, setEmail] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [fieldErrors, setFieldErrors] = useState({});
  const [notice, setNotice] = useState(() =>
    registered
      ? { tone: "success", text: "Compte créé avec succès ! Vous pouvez maintenant vous connecter." }
      : null
  );
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const existing = getSession();
    if (existing) {
      const destination =
        next && next.startsWith("/") && !next.startsWith("//")
          ? next
          : homeFor(existing.utilisateur.role);
      router.replace(destination);
    }
  }, [next, router]);

  async function submit(e) {
    e.preventDefault();
    setNotice(null);

    const errs = {};
    if (!email.trim()) errs.email = "L'email est obligatoire.";
    if (!motDePasse) errs.motDePasse = "Le mot de passe est obligatoire.";
    if (Object.keys(errs).length > 0) {
      setFieldErrors(errs);
      return;
    }

    setLoading(true);
    setFieldErrors({});
    try {
      const reponse = await api("/api/auth/connexion", {
        method: "POST",
        body: { email: email.trim().toLowerCase(), motDePasse },
        auth: false,
      });
      saveSession(reponse);
      const destination =
        next && next.startsWith("/") && !next.startsWith("//")
          ? next
          : homeFor(reponse.utilisateur.role);
      router.push(destination);
    } catch (err) {
      if (err.fields && Object.keys(err.fields).length > 0) {
        setFieldErrors(err.fields);
      }
      setNotice({ tone: "error", text: err.message });
      setLoading(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="space-y-5">
      <Notice notice={notice} onClose={() => setNotice(null)} />

      <Field
        label="Email"
        type="email"
        autoComplete="email"
        required
        value={email}
        onChange={(e) => {
          setEmail(e.target.value);
          setFieldErrors((f) => ({ ...f, email: undefined }));
        }}
        error={fieldErrors.email}
      />

      <div>
        <label className="block">
          <span className={labelClass}>Mot de passe</span>
          <div className="relative">
            <input
              type={showPassword ? "text" : "password"}
              autoComplete="current-password"
              required
              value={motDePasse}
              onChange={(e) => {
                setMotDePasse(e.target.value);
                setFieldErrors((f) => ({ ...f, motDePasse: undefined }));
              }}
              aria-invalid={fieldErrors.motDePasse ? "true" : undefined}
              className={`${inputClass} pr-12 ${
                fieldErrors.motDePasse ? "border-red-400 focus:border-red-600" : ""
              }`}
            />
            <button
              type="button"
              onClick={() => setShowPassword((s) => !s)}
              aria-label={showPassword ? "Masquer le mot de passe" : "Afficher le mot de passe"}
              className="absolute right-4 top-1/2 -translate-y-1/2 text-muted hover:text-ink"
            >
              {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
        </label>
        {fieldErrors.motDePasse && (
          <span role="alert" className="mt-1.5 block text-xs font-medium text-red-600">
            {fieldErrors.motDePasse}
          </span>
        )}
      </div>

      <button type="submit" disabled={loading} className={`${btnPrimary} w-full py-3.5`}>
        {loading ? "Connexion…" : "Se connecter"}
      </button>

      <p className="text-center text-sm text-muted">
        Pas encore de compte ?{" "}
        <Link
          href={`/inscription${next ? `?next=${encodeURIComponent(next)}` : ""}`}
          className="font-medium text-ink underline underline-offset-4"
        >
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
