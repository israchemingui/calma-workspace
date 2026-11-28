import { Suspense } from "react";
import AuthLayout from "@/components/app/AuthLayout";
import InscriptionForm from "./InscriptionForm";

export const metadata = { title: "Créer un compte — Calma WorkSpace" };

/** US1.1 : créer un compte client. */
export default function InscriptionPage() {
  return (
    <AuthLayout title="Créer un compte" subtitle="Étudiant, lycéen, développeur ou entrepreneur : rejoignez Calma en une minute.">
      <Suspense fallback={null}>
        <InscriptionForm />
      </Suspense>
    </AuthLayout>
  );
}
