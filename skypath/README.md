# SkyPath: Flight Connection Search Engine

Full-stack prototype: **backend** (Spring Boot) loads `flights.json` on startup and exposes a search API; **frontend** (React + Vite) provides a search form and results (segments, layovers, duration, price) with validation, loading, empty, and error states.

## Run the application

### Option 1: Docker (both services)

From the **skypath** directory:

```bash
cd skypath
docker-compose up --build
```

- Open **http://localhost** in your browser (frontend on port 80; nginx proxies `/api` to the backend).
- Backend is also reachable at **http://localhost:8080** if needed.

### Option 2: Local development

**Backend**

```bash
cd skypath/backend
mvn spring-boot:run
```

API at **http://localhost:8080**.

**Frontend** (in another terminal)

```bash
cd skypath/frontend
npm install
npm run dev
```

Open **http://localhost:3000**. The Vite dev server proxies `/api` to the backend.

## Frontend

- **Search form:** Origin and destination (3-letter IATA), date picker.
- **Results:** Flight segments (times, airports, duration), layover info, total duration and price.
- **UX:** Input validation with clear errors, loading state, empty state when no results, API errors shown gracefully.

## API

### GET /api/search

| Parameter     | Required | Description                          |
|---------------|----------|--------------------------------------|
| `origin`      | Yes      | 3-letter IATA code (e.g. `JFK`)      |
| `destination` | Yes      | 3-letter IATA code (e.g. `LAX`)      |
| `date`        | Yes      | ISO date `YYYY-MM-DD` (e.g. `2024-03-15`) |

Example: `GET /api/search?origin=JFK&destination=LAX&date=2024-03-15`

Response: `{ "itineraries": [ { "segments", "layovers", "totalDuration", "totalPrice" }, ... ] }`  
Results are sorted by total travel time (shortest first).

## Connection rules (implemented)

- **Minimum layover (domestic):** 45 minutes  
- **Minimum layover (international):** 90 minutes  
- **Maximum layover:** 6 hours  
- **Same airport:** No airport change during a connection (e.g. no JFK→LGA).  
- **Time zones:** Local times in data; layovers and total duration are timezone-aware.

## Tech stack

- **Backend:** Java 17, Spring Boot 3.2, in-memory data from `flights.json`.  
- **Frontend:** React 18, Vite 5; dark UI with basic responsive layout.

## Project layout

```
skypath/
├── backend/           # Spring Boot
│   ├── src/.../api/   # REST controller, DTOs
│   ├── src/.../config/# FlightDataLoader, CORS
│   ├── src/.../model/
│   ├── src/.../service/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/          # React + Vite
│   ├── src/           # App, SearchForm, Results
│   ├── Dockerfile     # build + nginx
│   ├── nginx.conf     # serves SPA, proxies /api to backend
│   └── package.json
├── docker-compose.yml # backend + frontend
└── README.md
```

## Test cases (from instructions)

| Search                | Expected behaviour                |
|-----------------------|-----------------------------------|
| JFK → LAX, 2024-03-15 | Direct and multi-stop options     |
| SFO → NRT, 2024-03-15 | 90 min min layover (international)|
| BOS → SEA, 2024-03-15 | No direct; connections only       |
| JFK → JFK, 2024-03-15 | Validation error                  |
| XXX → LAX, 2024-03-15 | Unknown airport error             |
| SYD → LAX, 2024-03-15 | Date-line handled (timezones)     |
