# MPC Sample Digger

[![Java](https://img.shields.io/badge/Java-21-181b20?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-2ea4e6?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-20242b?style=flat-square&logo=react&logoColor=61dafb)](https://react.dev/)
[![Vite](https://img.shields.io/badge/Vite-6-181b20?style=flat-square&logo=vite&logoColor=white)](https://vite.dev/)
[![OpenAPI](https://img.shields.io/badge/Swagger-OpenAPI%203-e04133?style=flat-square&logo=swagger&logoColor=white)](http://localhost:8080/swagger-ui.html)

**YouTube rare sample digging deck** built for beatmakers who resample PC audio directly into an Akai MPC, E-mu SP-1200, or hardware sampler.

Styled after the classic **E-mu SP-1200** (Gunmetal Dark & Cool Steel Light modes) with tactile cue pads, BPM tap tempo, smart pagination, and zero-mouse keyboard navigation.

---

## Highlights

- **Rare Sample Collection (YouTube Data API v3)** — Filter tracks by genre preset, custom keyword, view count ceiling (rarity), and duration. Automatically tracks `nextPageToken` per query so repeated collections keep digging deeper without duplicates.
- **SP-1200 Inspired Digging Deck** — Tactile 4-slot `CUE PADS` with instant chop jump and hit feedback, LCD time & BPM readout, quick jump (`-10s` / `+10s` / `25%` / `50%` / `75%`), and playback speed (`0.5x`–`1.5x`).
- **Keyboard-First Workflow** — Dig through samples hands-free with `Space` (play/pause), `R` (random), `←` / `→` (prev/next with playback history), `1`–`4` (cue pads), and `T` (tap tempo).
- **Autoplay & Smart Skip** — Automatically advances when a track ends or when an embed-restricted video is encountered.
- **Zero-DB Setup (v1)** — Runs out of the box with an in-memory repository (`TrackRepository` interface ready for future DB persistence).

---

## Architecture

```mermaid
flowchart LR
    UI["React 19 + Vite Deck\n(SP-1200 UI · YouTube IFrame)"] -- "/api/*" --> API["Spring Boot 4 REST API\n(Track & Collect Controllers)"]
    API --> Store["InMemoryTrackRepository\n(TrackRepository)"]
    API --> YT["YouTube Data API v3\n(/search + /videos · nextPageToken)"]
```

### Project Layout

```text
mpc-sample-digger/
├── back/                           # Spring Boot 4 (Java 21) REST API
│   ├── .env.example                # Environment variable template
│   └── src/main/java/com/mpcdigger/
│       ├── common/
│       │   ├── config/             # CORS, OpenAPI/Swagger, YouTube API properties
│       │   └── exception/          # Global exception handler
│       ├── track/
│       │   ├── controller/         # Track listing, random, favorite, skip, loop APIs
│       │   ├── dto/                # Request / response records
│       │   ├── model/              # SampleTrack, SampleGenre
│       │   ├── repository/         # TrackRepository + InMemoryTrackRepository
│       │   └── service/            # TrackService
│       └── youtube/
│           ├── client/             # YoutubeApiClient (nextPageToken), YoutubeDurationParser
│           ├── controller/         # Presets & collection endpoints
│           ├── dto/                # CollectRequest, CollectResponse, PresetsResponse
│           └── service/            # YoutubeCollectService
└── front/                          # React 19 + Vite frontend
    └── src/
        ├── api/                    # REST client
        ├── components/             # TopBar, DeckPanel, CratePanel, CollectModal
        ├── utils/                  # Time & view count formatters
        ├── App.jsx                 # Deck state, YouTube player, keyboard shortcuts
        └── styles.css              # SP-1200 Dark / Light theme tokens
```

---

## Getting Started

### Prerequisites
- **Java 21+**
- **Node.js 20+**
- **YouTube Data API v3 Key** (free — 10,000 units/day quota on Google Cloud Console)

### 1. Configure API Key
Copy `back/.env.example` to `back/.env.dev` (git-ignored) and paste your YouTube Data API v3 key:

```dotenv
YOUTUBE_API_KEY=AIzaSy...your_api_key
SERVER_PORT=8080
```

> **Quota note**: Each `+ Collect` call uses **101 units** (`search.list` 100 + `videos.list` 1) regardless of result count (up to 50 tracks). With the free 10,000 daily units, you can run ~99 collections (~4,950 tracks) per day at zero cost.

### 2. Run Backend
```powershell
cd back
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
```

- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### 3. Run Frontend
Vite automatically proxies `/api` requests to `http://localhost:8080`.

```powershell
cd front
npm install
npm run dev
```

Open **`http://localhost:5173`** in your browser.

---

## Keyboard Shortcuts

| Key | Action |
| :--- | :--- |
| `Space` | Play / Pause |
| `R` | Dig random track |
| `←` / `→` | Previous / Next track (with history) |
| `Shift` + `←` / `→` | Seek `-10s` / `+10s` |
| `1` – `4` | Set cue pad / Jump to cue point |
| `Shift` + `1` – `4` | Clear specific cue pad |
| `T` | BPM tap tempo |
| `F` | Toggle favorite |
| `S` | Skip track & jump to next random |

---

## REST API Overview

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/collect/presets` | List genre presets & YouTube API key status |
| `POST` | `/api/collect` | Collect rare YouTube tracks (with `nextPageToken` pagination) |
| `GET` | `/api/tracks` | List collected samples (newest first, filterable) |
| `GET` | `/api/tracks/random` | Pick a random track matching active filters |
| `PATCH` | `/api/tracks/{id}/favorite` | Toggle favorite state |
| `PATCH` | `/api/tracks/{id}/skip` | Toggle skip state |
| `PATCH` | `/api/tracks/{id}/loop` | Save A-B loop range |

---

## Testing

```powershell
# Backend unit & OpenAPI integration tests
cd back
.\gradlew.bat test

# Frontend production build check
cd front
npm run build
```
