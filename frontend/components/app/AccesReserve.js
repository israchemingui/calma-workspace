"use client";

import Link from "next/link";
import { homeFor } from "@/lib/session";
import { btnPrimary, card } from "@/lib/styles";

/** Affiche les enfants si le rôle est autorisé, sinon un lien vers l'espace de l'utilisateur. */
export default function AccesReserve({ role, autorises, libelle, children }) {
  if (autorises.includes(role)) return children;
  return (
    <div className={card}>
      <p>Cet espace est réservé {libelle}.</p>
      <Link href={homeFor(role)} className={`${btnPrimary} mt-6`}>Aller à mon espace</Link>
    </div>
  );
}
