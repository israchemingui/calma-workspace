"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { Eye, EyeOff } from "lucide-react";
import { api } from "@/lib/api";
import { TYPE_PROFIL } from "@/lib/labels";
import { btnPrimary, input as inputClass, label as labelClass } from "@/lib/styles";
import { Field, Notice } from "@/components/app/ui";

const VIDE = {
  prenom: "",
  nom: "",
  email: "",
  motDePasse: "",
  confirmationMotDePasse: "",
  telephone: "",
  typeProfil: "ETUDIANT",
  dateNaissance: "",
  etablissement: "",
};

const PHONE_REGEX = /^(\+216)?[0-9]{8}$/;

function evaluatePassword(password) {
  const pwd = password || "";
  return {
    minLength: pwd.length >= 8,
    hasUpper: /[A-Z]/.test(pwd),
    hasLower: /[a-z]/.test(pwd),
    hasDigit: /[0-9]/.test(pwd),
    hasSpecial: /[^A-Za-z0-9]/.test(pwd),
  };
}

export default function InscriptionForm() {
  const router = useRouter();
  const next = useSearchParams().get("next");
  const [form, setForm] = useState(VIDE);
  const [fieldErrors, setFieldErrors] = useState({});
  const [notice, setNotice] = useState(null);
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const checks = useMemo(() => evaluatePassword(form.motDePasse), [form.motDePasse]);
  const score = useMemo(
    () => Object.values(checks).filter(Boolean).length,
    [checks]
  );

  const passwordMismatch =
    Boolean(form.confirmationMotDePasse) &&
    form.motDePasse !== form.confirmationMotDePasse;

  const orgLabel =
    form.typeProfil === "ETUDIANT" || form.typeProfil === "ELEVE_SECONDAIRE"
      ? "Établissement (optionnel)"
      : "Entreprise (optionnel)";

  const maxBirthDate = useMemo(() => {
    const d = new Date();
    d.setDate(d.getDate() - 1);
    return d.toISOString().split("T")[0];
  }, []);

  const set = (champ) => (e) => {
    const value = e.target.value;
    setForm((f) => ({ ...f, [champ]: value }));
    setFieldErrors((errs) => {
      if (!errs[champ]) return errs;
      const copy = { ...errs };
      delete copy[champ];
      return copy;
    });
  };

  function validateClient() {
    const errs = {};
    if (form.prenom.trim().length < 2 || form.prenom.trim().length > 50) {
      errs.prenom = "Le prénom doit contenir entre 2 et 50 caractères.";
    }
    if (form.nom.trim().length < 2 || form.nom.trim().length > 50) {
      errs.nom = "Le nom doit contenir entre 2 et 50 caractères.";
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      errs.email = "Veuillez saisir une adresse email valide.";
    }
    if (form.telephone.trim() && !PHONE_REGEX.test(form.telephone.trim())) {
      errs.telephone = "Numéro tunisien de 8 chiffres requis (préfixe +216 accepté).";
    }
    if (form.dateNaissance && form.dateNaissance > maxBirthDate) {
      errs.dateNaissance = "La date de naissance doit être dans le passé.";
    }
    if (score < 5) {
      errs.motDePasse =
        "Le mot de passe doit respecter toutes les règles ci-dessous.";
    }
    if (form.motDePasse !== form.confirmationMotDePasse) {
      errs.confirmationMotDePasse = "Les mots de passe ne correspondent pas.";
    }
    return errs;
  }

  async function submit(e) {
    e.preventDefault();
    setNotice(null);
    const clientErrors = validateClient();
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      return;
    }

    setLoading(true);
    setFieldErrors({});
    try {
      const body = {
        prenom: form.prenom.trim(),
        nom: form.nom.trim(),
        email: form.email.trim().toLowerCase(),
        motDePasse: form.motDePasse,
        typeProfil: form.typeProfil,
        dateNaissance: form.dateNaissance || null,
        telephone: form.telephone.trim() || null,
        etablissement: form.etablissement.trim() || null,
      };
      await api("/api/auth/inscription", { method: "POST", body, auth: false });
      const params = new URLSearchParams({ registered: "1" });
      if (next && next.startsWith("/") && !next.startsWith("//")) {
        params.set("next", next);
      }
      router.push(`/connexion?${params.toString()}`);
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

      <div className="grid gap-5 sm:grid-cols-2">
        <Field
          label="Prénom"
          required
          autoComplete="given-name"
          value={form.prenom}
          onChange={set("prenom")}
          error={fieldErrors.prenom}
        />
        <Field
          label="Nom"
          required
          autoComplete="family-name"
          value={form.nom}
          onChange={set("nom")}
          error={fieldErrors.nom}
        />
      </div>

      <Field
        label="Email"
        type="email"
        required
        autoComplete="email"
        value={form.email}
        onChange={set("email")}
        error={fieldErrors.email}
      />

      <div>
        <label className="block">
          <span className={labelClass}>Mot de passe</span>
          <div className="relative">
            <input
              type={showPassword ? "text" : "password"}
              required
              autoComplete="new-password"
              value={form.motDePasse}
              onChange={set("motDePasse")}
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

        {form.motDePasse && (
          <div className="mt-2 space-y-1.5" aria-live="polite">
            <div className="flex items-center gap-2">
              <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-line">
                <div
                  className={`h-full transition-all ${
                    score <= 2 ? "bg-red-500" : score <= 4 ? "bg-amber-500" : "bg-emerald-600"
                  }`}
                  style={{ width: `${(score / 5) * 100}%` }}
                />
              </div>
              <span className="text-xs font-medium text-muted">
                {score <= 2 ? "Faible" : score <= 4 ? "Moyen" : "Fort"}
              </span>
            </div>
            <ul className="flex flex-wrap gap-x-4 gap-y-1 text-xs text-muted">
              <li className={checks.minLength ? "font-medium text-emerald-700" : ""}>8+ caractères</li>
              <li className={checks.hasUpper ? "font-medium text-emerald-700" : ""}>1 majuscule</li>
              <li className={checks.hasLower ? "font-medium text-emerald-700" : ""}>1 minuscule</li>
              <li className={checks.hasDigit ? "font-medium text-emerald-700" : ""}>1 chiffre</li>
              <li className={checks.hasSpecial ? "font-medium text-emerald-700" : ""}>1 caractère spécial</li>
            </ul>
          </div>
        )}

        {fieldErrors.motDePasse && (
          <span role="alert" className="mt-1.5 block text-xs font-medium text-red-600">
            {fieldErrors.motDePasse}
          </span>
        )}
      </div>

      <Field
        label="Confirmer le mot de passe"
        type={showPassword ? "text" : "password"}
        required
        autoComplete="new-password"
        value={form.confirmationMotDePasse}
        onChange={set("confirmationMotDePasse")}
        error={
          fieldErrors.confirmationMotDePasse ||
          (passwordMismatch ? "Les mots de passe ne correspondent pas." : undefined)
        }
      />

      <Field
        label="Profil"
        as="select"
        value={form.typeProfil}
        onChange={set("typeProfil")}
        error={fieldErrors.typeProfil}
      >
        {Object.entries(TYPE_PROFIL).map(([v, l]) => (
          <option key={v} value={v}>
            {l}
          </option>
        ))}
      </Field>

      <div className="grid gap-5 sm:grid-cols-2">
        <Field
          label="Date de naissance"
          type="date"
          max={maxBirthDate}
          value={form.dateNaissance}
          onChange={set("dateNaissance")}
          error={fieldErrors.dateNaissance}
        />
        <Field
          label="Téléphone"
          type="tel"
          autoComplete="tel"
          placeholder="+21622334455"
          value={form.telephone}
          onChange={set("telephone")}
          error={fieldErrors.telephone}
        />
      </div>

      <Field
        label={orgLabel}
        value={form.etablissement}
        onChange={set("etablissement")}
        error={fieldErrors.etablissement}
      />

      <button
        type="submit"
        disabled={loading || passwordMismatch}
        className={`${btnPrimary} w-full py-3.5`}
      >
        {loading ? "Création…" : "Créer mon compte"}
      </button>

      <p className="text-center text-sm text-muted">
        Déjà inscrit ?{" "}
        <Link href="/connexion" className="font-medium text-ink underline underline-offset-4">
          Se connecter
        </Link>
      </p>
    </form>
  );
}
