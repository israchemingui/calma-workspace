import Image from "next/image";
import Link from "next/link";
import { hero } from "@/data/content";

/** Mise en page des écrans de connexion / inscription : formulaire + photo. */
export default function AuthLayout({ title, subtitle, children }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <div className="flex flex-col px-5 py-8 md:px-12">
        <Link href="/" className="text-xl font-semibold tracking-tight">
          Calma <span className="text-muted">WorkSpace</span>
        </Link>
        <main className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-12">
          <h1 className="text-4xl font-medium tracking-tight">{title}</h1>
          <p className="mt-3 text-muted">{subtitle}</p>
          <div className="mt-10">{children}</div>
        </main>
      </div>
      <div className="relative hidden p-4 lg:block">
        <div className="relative h-full overflow-hidden rounded-[2.5rem]">
          <Image src={hero.image} alt={hero.imageAlt} fill sizes="50vw" className="object-cover" />
          <div className="absolute inset-0 bg-black/30" aria-hidden="true" />
          <p className="absolute bottom-10 left-10 max-w-sm text-2xl font-medium text-white">{hero.tagline}</p>
        </div>
      </div>
    </div>
  );
}
