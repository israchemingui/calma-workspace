"use client";

import { useEffect, useState } from "react";
import { Badge, Field, Notice } from "@/components/app/ui";
import { api } from "@/lib/api";
import { btnPrimary, card } from "@/lib/styles";

/** US2.3 : catalogue des équipements attribuables aux salles. */
export default function Equipements() {
  const [equipements, setEquipements] = useState(null);
  const [nom, setNom] = useState("");
  const [notice, setNotice] = useState(null);
  const [rechargement, setRechargement] = useState(0);

  useEffect(() => {
    let actif = true;
    api("/api/equipements")
      .then((e) => actif && setEquipements(e))
      .catch((e) => actif && setNotice({ tone: "error", text: e.message }));
    return () => { actif = false; };
  }, [rechargement]);

  async function ajouter(e) {
    e.preventDefault();
    setNotice(null);
    try {
      await api("/api/equipements", { method: "POST", body: { nom } });
      setNotice({ tone: "success", text: `Équipement « ${nom} » ajouté.` });
      setNom("");
      setRechargement((n) => n + 1);
    } catch (err) {
      setNotice({ tone: "error", text: err.message });
    }
  }

  return (
    <div className="space-y-6">
      <Notice notice={notice} onClose={() => setNotice(null)} />
      <form onSubmit={ajouter} className={`${card} flex flex-col gap-4 sm:flex-row sm:items-end`}>
        <Field label="Nouvel équipement" required maxLength={50} value={nom} onChange={(e) => setNom(e.target.value)} className="flex-1" />
        <button type="submit" className={btnPrimary}>Ajouter</button>
      </form>
      <div className={card}>
        {!equipements ? (
          <p className="text-sm text-muted">Chargement…</p>
        ) : (
          <ul className="flex flex-wrap gap-2">
            {equipements.map((e) => <li key={e.id}><Badge>{e.nom}</Badge></li>)}
          </ul>
        )}
      </div>
    </div>
  );
}
