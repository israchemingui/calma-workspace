import { Suspense } from "react";
import AuthLayout from "@/components/app/AuthLayout";
import ConnexionForm from "./ConnexionForm";

export const metadata = { title: "Connexion — Calma WorkSpace" };

/** US1.2 : se connecter. */
export default function ConnexionPage() {
  return (
    <AuthLayout title="Bon retour" subtitle="Connectez-vous pour réserver une salle ou gérer le centre.">
      <Suspense fallback={null}>
        <ConnexionForm />
      </Suspense>
    </AuthLayout>
  );
}
