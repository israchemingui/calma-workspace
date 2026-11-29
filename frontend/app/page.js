import Navbar from "@/components/Navbar";
import Hero from "@/components/Hero";
import Intro from "@/components/Intro";
import CardCarousel from "@/components/CardCarousel";
import Stats from "@/components/Stats";
import FeatureSection from "@/components/FeatureSection";
import Services from "@/components/Services";
import About from "@/components/About";
import Portfolio from "@/components/Portfolio";
import CTA from "@/components/CTA";
import Footer from "@/components/Footer";

/** Page d'accueil (vitrine). Les sections sont dans /components, les textes dans /data/content.js. */
export default function Home() {
  return (
    <>
      <Navbar />
      <main>
        <Hero />
        <Intro />
        <CardCarousel />
        <Stats />
        <FeatureSection />
        <Services />
        <About />
        <Portfolio />
        <CTA />
      </main>
      <Footer />
    </>
  );
}
