"use client";

import { useEffect, useState } from "react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { ROLE } from "@/lib/labels";
import { btnPrimary, btnSecondary, card, input } from "@/lib/styles";

const ROLES_PERSONNEL = ["AGENT_SUIVI", "AGENT_PAIEMENT", "GERANT"];
const VIDE = { prenom: "", nom: "", email: "", motDePasse: "", telephone: "", role: "AGENT_SUIVI" };

/** US1.3 : le gérant crée les comptes des agents et leur attribue un rôle. */
export default function Personnel({ moi }) {
  const [personnel, setPersonnel] = useState(null);
  const [form, setForm] = useState(VIDE);
  const [notice, setNotice] = useState(null);
  const [rechargement, setRechargement] = useState(0);

  useEffect(() => {
    let actif = true;
    api("/api/personnel")
      .then((p) => actif && setPersonnel(p))
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
  }, [rechargement]);

  const set = (champ) => (e) => setForm((f) => ({ ...f, [champ]: e.target.value }));

  async function action(fn, succes) {
    setNotice(null);
    try {
      await fn();
      setNotice({ tone: "success", text: succes });
      setRechargement((n) => n + 1);
      return true;
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
      return false;
    }
  }

  async function creer(e) {
    e.preventDefault();
    const ok = await action(
      () => api("/api/personnel", { method: "POST", body: { ...form, telephone: form.telephone || null } }),
      `Compte créé pour ${form.prenom} ${form.nom} (${ROLE[form.role]}).`,
    );
    if (ok) setForm(VIDE);
  }

  return (
    <div className="space-y-6">
      <Notice notice={notice} onClose={() => setNotice(null)} />

      <form onSubmit={creer} className={`${card} grid gap-5 md:grid-cols-3`}>
        <h2 className="text-xl font-semibold md:col-span-3">Créer un compte agent</h2>
        <Field label="Prénom" required value={form.prenom} onChange={set("prenom")} />
        <Field label="Nom" required value={form.nom} onChange={set("nom")} />
        <Field label="Rôle" as="select" value={form.role} onChange={set("role")}>
          {ROLES_PERSONNEL.map((r) => <option key={r} value={r}>{ROLE[r]}</option>)}
        </Field>
        <Field label="Email" type="email" required value={form.email} onChange={set("email")} />
        <Field label="Mot de passe (8 min.)" type="password" minLength={8} required autoComplete="new-password"
          value={form.motDePasse} onChange={set("motDePasse")} />
        <Field label="Téléphone" type="tel" value={form.telephone} onChange={set("telephone")} />
        <button type="submit" className={`${btnPrimary} md:col-span-3 md:justify-self-start`}>Créer le compte</button>
      </form>

      {!personnel ? (
        <p className="text-sm text-muted">Chargement…</p>
      ) : personnel.length === 0 ? (
        <Empty>Aucun membre du personnel.</Empty>
      ) : (
        <ul className="space-y-3">
          {personnel.map((p) => {
            const estMoi = p.email === moi.email;
            return (
              <li key={p.id} className={`${card} flex flex-wrap items-center justify-between gap-4`}>
                <div>
                  <p className="font-semibold">
                    {p.prenom} {p.nom} {estMoi && <span className="text-sm font-normal text-muted">(vous)</span>}
                  </p>
                  <p className="text-sm text-muted">{p.email}</p>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <Badge tone={p.actif ? "success" : "muted"}>{p.actif ? "Actif" : "Désactivé"}</Badge>
                  <label className="sr-only" htmlFor={`role-${p.id}`}>Rôle de {p.prenom} {p.nom}</label>
                  <select
                    id={`role-${p.id}`}
                    value={p.role}
                    disabled={estMoi}
                    onChange={(e) => action(() => api(`/api/personnel/${p.id}/role`, { method: "PATCH", body: { role: e.target.value } }),
                      `Rôle mis à jour : ${ROLE[e.target.value]}.`)}
                    className={`${input} w-auto py-2`}
                  >
                    {ROLES_PERSONNEL.map((r) => <option key={r} value={r}>{ROLE[r]}</option>)}
                  </select>
                  {!estMoi && (
                    <button type="button" className={btnSecondary}
                      onClick={() => action(() => api(`/api/personnel/${p.id}/statut`, { method: "PATCH", body: { actif: !p.actif } }),
                        p.actif ? "Compte désactivé." : "Compte réactivé.")}>
                      {p.actif ? "Désactiver" : "Réactiver"}
                    </button>
                  )}
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
}
