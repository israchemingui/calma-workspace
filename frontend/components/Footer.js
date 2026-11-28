import { Mail, MapPin, Phone } from "lucide-react";
import { brand, footer, navLinks } from "@/data/content";

/* Icônes de réseaux sociaux (lucide ne fournit plus les logos de marques). */
const SOCIAL_ICONS = {
  Instagram: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="h-4 w-4" aria-hidden="true">
      <rect x="3" y="3" width="18" height="18" rx="5" />
      <circle cx="12" cy="12" r="4" />
      <circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none" />
    </svg>
  ),
  Facebook: (
    <svg viewBox="0 0 24 24" fill="currentColor" className="h-4 w-4" aria-hidden="true">
      <path d="M14 8h3V4h-3c-2.8 0-4.5 1.8-4.5 4.6V11H7v4h2.5v7h4v-7H16l.5-4h-3V8.8c0-.5.3-.8.5-.8Z" />
    </svg>
  ),
  Linkedin: (
    <svg viewBox="0 0 24 24" fill="currentColor" className="h-4 w-4" aria-hidden="true">
      <path d="M4 9h4v12H4zM6 3a2 2 0 1 1 0 4 2 2 0 0 1 0-4Zm4 6h3.8v1.7c.6-1 1.9-2 3.9-2 4 0 4.3 2.6 4.3 6V21h-4v-5.6c0-1.4 0-3.1-1.9-3.1S12 13.8 12 15.3V21h-2z" />
    </svg>
  ),
};

export default function Footer() {
  return (
    <footer id="contact" className="bg-ink-soft text-white">
      <div className="mx-auto grid max-w-7xl gap-12 px-5 py-16 md:grid-cols-3 md:px-8">
        <div>
          <p className="text-2xl font-semibold tracking-tight">
            {brand.name} <span className="text-white/50">WorkSpace</span>
          </p>
          <p className="mt-3 text-sm text-white/60">{footer.hours}</p>
          <ul className="mt-6 flex gap-3">
            {footer.socials.map((s) => (
              <li key={s.label}>
                <a href={s.href} aria-label={s.label}
                  className="grid h-10 w-10 place-items-center rounded-full border border-white/20 transition hover:bg-white hover:text-ink">
                  {SOCIAL_ICONS[s.icon]}
                </a>
              </li>
            ))}
          </ul>
        </div>

        <nav aria-label="Liens du pied de page">
          <ul className="grid grid-cols-2 gap-3 text-sm text-white/70">
            {navLinks.map((l) => (
              <li key={l.href}>
                <a href={l.href} className="hover:text-white">{l.label}</a>
              </li>
            ))}
          </ul>
        </nav>

        <address className="space-y-3 text-sm not-italic text-white/70">
          <p className="flex items-center gap-3"><MapPin className="h-4 w-4" aria-hidden="true" />{footer.contact.address}</p>
          <p className="flex items-center gap-3"><Phone className="h-4 w-4" aria-hidden="true" />{footer.contact.phone}</p>
          <p className="flex items-center gap-3"><Mail className="h-4 w-4" aria-hidden="true" />
            <a href={`mailto:${footer.contact.email}`} className="hover:text-white">{footer.contact.email}</a>
          </p>
        </address>
      </div>
      <p className="border-t border-white/10 py-6 text-center text-xs text-white/40">
        © {footer.year} {brand.fullName}. Projet Scrum D-IINFO.
      </p>
    </footer>
  );
}
