# MPC Sample Digger

A **YouTube rare sample digging web app** designed for resampling PC audio directly into an Akai MPC or hardware sampler, styled after the classic **E-mu SP-1200** with dark/light modes, tactile cue pads, BPM tap tempo, and keyboard-first navigation.

## Project Structure
```text
mpc-sample-digger/
├── back/   # Spring Boot 4 (Java 21) REST API + YouTube collector + in-memory store
└── front/  # React 19 + Vite frontend (SP-1200 inspired digging deck)
```

### Backend Packages (`com.mpcdigger`)
```text
com.mpcdigger
├── common/
│   ├── config/      # CORS, OpenAPI/Swagger, YouTube API properties
│   └── exception/   # Global API exception handler
├── track/
│   ├── controller/  # Track listing, random dig, favorite, skip, loop APIs
│   ├── dto/         # Request / response DTOs
│   ├── model/       # Domain models (SampleTrack, SampleGenre)
│   ├── repository/  # TrackRepository interface + InMemoryTrackRepository
│   └── service/     # Track business logic
└── youtube/
    ├── client/      # YouTube Data API v3 client (with nextPageToken pagination)
    ├── controller/  # Genre presets & collection endpoints
    ├── dto/         # Collection request / response DTOs
    └── service/     # Rarity / duration filtering & collection service
```

---

## 1. Backend (`back/`)

### Setup YouTube Data API v3 (`dev` profile)
1. Enable **YouTube Data API v3** in Google Cloud Console and create a free **API Key** (`AIza...`).
2. Copy `back/.env.example` to `back/.env.dev` and paste your key:
   ```dotenv
   YOUTUBE_API_KEY=your_youtube_data_api_v3_key
   SERVER_PORT=8080
   ```
3. Run the backend with the `dev` profile:
   ```powershell
   cd back
   .\gradlew.bat bootRun --args="--spring.profiles.active=dev"
   ```

### Swagger / OpenAPI Docs
Once the backend is running:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

---

## 2. Frontend (`front/`)
Vite automatically proxies `/api` requests to `http://localhost:8080`.

```powershell
cd front
npm install
npm run dev
```
Open **`http://localhost:5173`** in your browser.

---

## Keyboard Shortcuts
- `Space`: Play / Pause
- `R`: Random track
- `←` / `→`: Previous / Next track
- `Shift + ←` / `Shift + →`: Seek -10s / +10s
- `1` – `4`: Set cue pad / Jump to cue (`Shift + 1–4` to clear pad)
- `T`: BPM tap tempo
- `F`: Toggle favorite
- `S`: Skip track & load next random
