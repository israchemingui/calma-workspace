# Calma WorkSpace — Frontend

Next.js 16 (App Router) + Tailwind CSS 4 + lucide-react.

- **`/`**: landing page (Navbar, Hero, BookingBar, Intro, CardCarousel, Stats, FeatureSection, Services, About, Portfolio, CTA, Footer).
- **`/connexion`, `/inscription`**: sign-in and client sign-up (US1.1, US1.2).
- **`/espace`**: client area. Search for available rooms, book, view the planning, see booking history, edit or cancel a booking (US3.1–US3.3), view your profile.
- **`/gerant`**: manager area. Rooms (US2.2, US2.3), staff (US1.3) and equipment.

## Running it

You need Node.js 20+ and the backend running.

```bash
# 1. Backend (from the backend/ folder), on http://localhost:8081
./mvnw spring-boot:run

# 2. Frontend (from the frontend/ folder), on http://localhost:3000
npm install
npm run dev
```

Demo manager account: `gerant@calma.tn` / `Gerant123!`. Create a client account at `/inscription`.

The browser calls `/api/...` on port 3000, and Next.js forwards those requests to the backend (`rewrites` in `next.config.mjs`), so the backend needs no CORS setup. If the backend runs on a different URL:

```bash
BACKEND_URL=http://localhost:9090 npm run dev
```

> The backend uses MySQL/MariaDB (`calma_workspace` database, created automatically; XAMPP by default: `root` with no password). Data is kept between restarts. Without MySQL, start the backend with `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2` (in-memory database, wiped on shutdown).

## Customizing

| What | Where |
|---|---|
| Text, numbers, images | `data/content.js` (single file) |
| Colors | the `@theme` block in `app/globals.css` (`--color-canvas`, `--color-ink`, `--color-muted`…). The Tailwind classes `bg-canvas`, `text-ink`… follow automatically |
| Font | `app/layout.js`: replace `Outfit` with another Google font (e.g. `Inter`) |
| Images | change the URLs in `data/content.js`, or put a file in `public/images/` and use `"/images/my-photo.jpg"`. For an external domain other than Unsplash, add it to `images.remotePatterns` in `next.config.mjs` |
| Button styles, fields, cards | `lib/styles.js` |

## Structure

```
app/            pages (landing, connexion, inscription, espace, gerant)
components/     landing page sections + app/ (shared components of the logged-in area)
data/content.js all the editable content
lib/            api.js (backend calls), session.js (JWT token), labels.js (French labels), styles.js
```
