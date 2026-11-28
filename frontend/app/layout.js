import { Outfit } from "next/font/google";
import "./globals.css";

// Pour changer de police : remplacez Outfit par une autre police Google (ex. Inter).
const outfit = Outfit({
  variable: "--font-outfit",
  subsets: ["latin"],
});

export const metadata = {
  title: "Calma WorkSpace — Espaces de travail et de révision",
  description:
    "Réservez une salle calme pour réviser, travailler seul ou en équipe, organiser une réunion ou une formation.",
};

export default function RootLayout({ children }) {
  return (
    <html lang="fr" className={`${outfit.variable} antialiased`}>
      <body className="min-h-screen font-sans">{children}</body>
    </html>
  );
}
