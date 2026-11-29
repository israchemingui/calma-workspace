/*
 * Tout le contenu éditable du site : textes, chiffres et images.
 * Pour remplacer une image, changez son URL ici (Unsplash) ou mettez un fichier
 * dans /public/images et utilisez "/images/mon-fichier.jpg".
 */

/** Construit une URL Unsplash optimisée. */
const unsplash = (id) => `https://images.unsplash.com/photo-${id}?auto=format&fit=crop&w=1600&q=80`;

export const brand = {
  name: "Calma",
  fullName: "Calma WorkSpace",
};

export const navLinks = [
  { label: "Espaces", href: "#espaces" },
  { label: "Tarifs", href: "#services" },
  { label: "Offres", href: "#atouts" },
  { label: "Partenaires", href: "#apropos" },
  { label: "Contact", href: "#contact" },
];

export const hero = {
  image: unsplash("1497366216548-37526070297c"),
  imageAlt: "Espace de travail lumineux avec de grandes tables en bois et des chaises design",
  headline: "Calma",
  tagline: "Des salles calmes pour réviser, travailler et se réunir.",
  description:
    "Au cœur de la ville, un centre pensé pour la concentration : réservez à l'heure ou à la journée, seul ou en groupe.",
};

/**
 * Barre de réservation. Les valeurs "value" correspondent aux types de salles du backend
 * (TypeSalle) ; "nature" est la nature de réservation proposée par défaut.
 */
export const booking = {
  roomTypes: [
    { value: "BOX_INDIVIDUEL", label: "Box individuel", nature: "REVISION_PERSONNELLE" },
    { value: "SALLE_REVISION", label: "Salle de révision", nature: "REVISION_GROUPE" },
    { value: "SALLE_REUNION", label: "Salle de réunion", nature: "REUNION" },
    { value: "SALLE_FORMATION", label: "Salle de formation", nature: "FORMATION_GROUPE" },
  ],
  maxVisitors: 30,
  openingHour: 8,
  closingHour: 22,
};

export const intro = {
  label: "Calma WorkSpace — depuis 2019",
  statement:
    "Étudiants, lycéens, développeurs et entrepreneurs : nous avons conçu chaque salle pour une seule chose, vous aider à vous concentrer. Lumière naturelle, silence, Wi-Fi rapide et un planning qui s'adapte à votre rythme.",
};

export const locations = {
  heading: "Nos espaces",
  cta: "Voir tous les espaces",
  items: [
    {
      title: "Box individuels",
      subtitle: "Pour réviser ou avancer seul, sans distraction",
      image: unsplash("1434030216411-0b793f4b4173"),
      alt: "Personne qui étudie seule à un bureau avec des livres",
    },
    {
      title: "Salles de révision",
      subtitle: "De 2 à 30 personnes pour travailler en groupe",
      image: unsplash("1523240795612-9a054b0db644"),
      alt: "Groupe d'étudiants travaillant ensemble autour d'une table",
    },
    {
      title: "Salles de réunion",
      subtitle: "Écran, tableau blanc et visioconférence",
      image: unsplash("1517502884422-41eaead166d4"),
      alt: "Salle de réunion moderne avec une grande table et des chaises",
    },
    {
      title: "Salles de formation",
      subtitle: "Jusqu'à 100 places et vidéoprojecteur",
      image: unsplash("1524758631624-e2822e304c36"),
      alt: "Grand espace de travail ouvert avec de nombreux postes",
    },
  ],
};

export const stats = [
  { value: 1200, suffix: " m²", label: "d'espaces de travail" },
  { value: 15, suffix: "+", label: "salles et box" },
  { value: 200, suffix: "+", label: "places assises" },
  { value: 14, suffix: " h", label: "d'ouverture par jour" },
];

export const feature = {
  label: "Pourquoi Calma",
  heading: "Un environnement pensé pour la concentration",
  text: "Chaque réservation est garantie : pas de double réservation, un temps de battement entre deux groupes et des salles adaptées à la nature de votre séance.",
  cta: "Réserver une salle",
  image: unsplash("1497366811353-6870744d04b2"),
  imageAlt: "Salle de travail calme avec plantes et grandes fenêtres",
  cards: [
    { icon: "CalendarCheck", title: "Réservation instantanée", text: "Disponibilités en temps réel, confirmation immédiate." },
    { icon: "Users", title: "Seul ou en groupe", text: "Du box individuel à la salle de formation." },
    { icon: "Wifi", title: "Tout équipé", text: "Wi-Fi rapide, écrans, tableaux blancs, prises." },
  ],
};

export const services = {
  heading: "Nos formules",
  items: [
    {
      number: "01",
      title: "À l'heure",
      text: "Réservez de 1 h à 8 h, par tranches de 30 minutes.",
      image: unsplash("1519389950473-47ba0277781c"),
      alt: "Personnes travaillant sur des ordinateurs portables",
    },
    {
      number: "02",
      title: "À la journée",
      text: "La salle est à vous de l'ouverture à la fermeture.",
      image: unsplash("1497215728101-856f4ea42174"),
      alt: "Bureau baigné de lumière avec vue sur la ville",
    },
    {
      number: "03",
      title: "Réunions",
      text: "Des salles équipées pour vos rendez-vous professionnels.",
      image: unsplash("1552664730-d307ca884978"),
      alt: "Équipe en réunion autour d'un tableau",
    },
    {
      number: "04",
      title: "Formations",
      text: "Accueillez vos apprenants dans un cadre professionnel.",
      image: unsplash("1517048676732-d65bc937f952"),
      alt: "Formateur présentant devant un groupe",
    },
  ],
};

export const about = {
  heading: "Un centre de confiance pour apprendre et entreprendre",
  text: "Depuis plus de cinq ans, Calma WorkSpace accompagne celles et ceux qui ont besoin d'un lieu calme et fiable. Notre équipe d'accueil veille au bon déroulement de chaque séance, du premier café à la dernière réservation de la journée.",
  stats: [
    { value: "25+", label: "établissements partenaires" },
    { value: "500+", label: "membres actifs" },
    { value: "98%", label: "de clients satisfaits" },
    { value: "15+", label: "salles équipées" },
  ],
  partners: ["Université Nova", "Lycée Horizon", "Tech Hub"],
};

export const portfolio = {
  heading: "Nos lieux en images",
  text: "Un aperçu des espaces que nos membres réservent chaque jour.",
  cta: "Voir plus de photos",
  items: [
    { caption: "Espace ouvert", image: unsplash("1527192491265-7e15c55b1ed2"), alt: "Espace de coworking ouvert avec postes de travail" },
    { caption: "Salle Atlas", image: unsplash("1604328698692-f76ea9498e76"), alt: "Salle de réunion avec grande table en bois" },
    { caption: "Coin détente", image: unsplash("1600508774634-4e11d34730e2"), alt: "Coin salon avec fauteuils confortables" },
    { caption: "Box Zen", image: unsplash("1541746972996-4e0b0f43e02a"), alt: "Poste de travail individuel épuré" },
    { caption: "Salle Carthage", image: unsplash("1556761175-b413da4baf72"), alt: "Personnes qui échangent dans une salle de travail" },
  ],
};

export const cta = {
  heading: "Prêt à trouver votre salle idéale ?",
  text: "Créez votre compte en une minute et réservez votre premier créneau.",
  button: "Créer mon compte",
};

export const footer = {
  contact: {
    address: "12 avenue de la Liberté, Tunis",
    phone: "+216 70 000 000",
    email: "contact@calma-workspace.tn",
  },
  hours: "Ouvert tous les jours, 08:00 – 22:00",
  year: 2026,
  socials: [
    { label: "Instagram", href: "#", icon: "Instagram" },
    { label: "Facebook", href: "#", icon: "Facebook" },
    { label: "LinkedIn", href: "#", icon: "Linkedin" },
  ],
};
