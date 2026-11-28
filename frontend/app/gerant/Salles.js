"use client";

import { useEffect, useState } from "react";
import { Badge, Empty, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { NATURE, TYPE_SALLE } from "@/lib/labels";
import { btnPrimary, btnSecondary, card } from "@/lib/styles";

const VIDE = { nom: "", description: "", type: "SALLE_REUNION", capacite: "8", equipementIds: [] };

/** US2.2 / US2.3 : ajouter, modifier, désactiver, supprimer des salles. */
export default function Salles() {
  const [salles, setSalles] = useState(null);
  const [equipements, setEquipements] = useState([]);
  const [form, setForm] = useState(VIDE);
  const [enEdition, setEnEdition] = useState(null); // id de la salle modifiée, ou null pour une création
  const [notice, setNotice] = useState(null);
  const [rechargement, setRechargement] = useState(0);

  useEffect(() => {
    let actif = true;
    Promise.all([api("/api/salles?inclureInactives=true"), api("/api/equipements")])
      .then(([s, e]) => {
        if (!actif) return;
        setSalles(s);
        setEquipements(e);
      })
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
  }, [rechargement]);

  const recharger = () => setRechargement((n) => n + 1);
  const set = (champ) => (e) => setForm((f) => ({ ...f, [champ]: e.target.value }));

  function basculerEquipement(id) {
    setForm((f) => ({
      ...f,
      equipementIds: f.equipementIds.includes(id) ? f.equipementIds.filter((x) => x !== id) : [...f.equipementIds, id],
    }));
  }

  function editer(s) {
    setEnEdition(s.id);
    setForm({ nom: s.nom, description: s.description ?? "", type: s.type, capacite: String(s.capacite), equipementIds: s.equipements.map((e) => e.id) });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function reinitialiser() {
    setEnEdition(null);
    setForm(VIDE);
  }

  /** Exécute une action, affiche son résultat et recharge la liste. */
  async function action(fn, succes) {
    setNotice(null);
    try {
      await fn();
      setNotice({ tone: "success", text: succes });
      recharger();
      return true;
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
      return false;
    }
  }

  async function enregistrer(e) {
    e.preventDefault();
    const body = { ...form, capacite: Number(form.capacite), description: form.description || null };
    const ok = await action(
      () => api(enEdition ? `/api/salles/${enEdition}` : "/api/salles", { method: enEdition ? "PUT" : "POST", body }),
      enEdition ? "Salle modifiée." : `Salle « ${form.nom} » créée.`,
    );
    if (ok) reinitialiser();
  }

  return (
    <div className="space-y-6">
      <Notice notice={notice} onClose={() => setNotice(null)} />

      <form onSubmit={enregistrer} className={`${card} grid gap-5 md:grid-cols-4`}>
        <h2 className="text-xl font-semibold md:col-span-4">{enEdition ? "Modifier la salle" : "Ajouter une salle"}</h2>
        <Field label="Nom" required maxLength={50} value={form.nom} onChange={set("nom")} className="md:col-span-2" />
        <Field label="Type" as="select" value={form.type} onChange={set("type")}>
          {Object.entries(TYPE_SALLE).map(([v, l]) => <option key={v} value={v}>{l}</option>)}
        </Field>
        <Field label="Capacité" type="number" min={1} max={100} required value={form.capacite} onChange={set("capacite")} />
        <Field label="Description" as="textarea" rows={2} maxLength={500} value={form.description} onChange={set("description")} className="md:col-span-4" />
        <fieldset className="md:col-span-4">
          <legend className="mb-2 px-2 text-xs font-medium uppercase tracking-wide text-muted">Équipements</legend>
          <div className="flex flex-wrap gap-2">
            {equipements.map((eq) => {
              const actif = form.equipementIds.includes(eq.id);
              return (
                <button key={eq.id} type="button" aria-pressed={actif} onClick={() => basculerEquipement(eq.id)}
                  className={`rounded-full px-4 py-2 text-sm transition ${actif ? "bg-ink text-white" : "border border-line bg-white hover:border-ink"}`}>
                  {eq.nom}
                </button>
              );
            })}
          </div>
        </fieldset>
        <p className="text-xs text-muted md:col-span-4">
          Box individuel : capacité 1. Révision et réunion : 2 à 30. Formation : 2 à 100.
        </p>
        <div className="flex gap-2 md:col-span-4">
          <button type="submit" className={btnPrimary}>{enEdition ? "Enregistrer" : "Ajouter la salle"}</button>
          {enEdition && <button type="button" onClick={reinitialiser} className={btnSecondary}>Annuler</button>}
        </div>
      </form>

      {!salles ? (
        <p className="text-sm text-muted">Chargement…</p>
      ) : salles.length === 0 ? (
        <Empty>Aucune salle. Ajoutez la première avec le formulaire ci-dessus.</Empty>
      ) : (
        <ul className="grid gap-4 md:grid-cols-2">
          {salles.map((s) => (
            <li key={s.id} className={`${card} ${s.active ? "" : "opacity-70"}`}>
              <div className="flex items-start justify-between gap-4">
                <div>
                  <h3 className="text-lg font-semibold">{s.nom}</h3>
                  <p className="text-sm text-muted">{TYPE_SALLE[s.type]} · {s.capacite} pers.</p>
                </div>
                <Badge tone={s.active ? "success" : "muted"}>{s.active ? "Active" : "Désactivée"}</Badge>
              </div>
              {s.description && <p className="mt-3 text-sm text-muted">{s.description}</p>}
              <p className="mt-3 text-xs text-muted">Accepte : {s.naturesAcceptees.map((n) => NATURE[n]).join(", ")}</p>
              {s.equipements.length > 0 && (
                <ul className="mt-3 flex flex-wrap gap-2">
                  {s.equipements.map((e) => <li key={e.id}><Badge tone="muted">{e.nom}</Badge></li>)}
                </ul>
              )}
              <div className="mt-5 flex flex-wrap gap-2">
                <button type="button" onClick={() => editer(s)} className={btnSecondary}>Modifier</button>
                <button type="button" className={btnSecondary}
                  onClick={() => action(() => api(`/api/salles/${s.id}/statut`, { method: "PATCH", body: { actif: !s.active } }),
                    s.active ? "Salle désactivée." : "Salle réactivée.")}>
                  {s.active ? "Désactiver" : "Réactiver"}
                </button>
                <button type="button" className={btnSecondary}
                  onClick={() => window.confirm(`Supprimer définitivement « ${s.nom} » ?`)
                    && action(() => api(`/api/salles/${s.id}`, { method: "DELETE" }), "Salle supprimée.")}>
                  Supprimer
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
