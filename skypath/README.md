# SkyPath: Flight Connection Search Engine

Full-stack prototype: **backend** (Spring Boot) loads `flights.json` on startup and exposes a search API; **frontend** (React + Vite) provides a search form and results (segments, layovers, duration, price) with validation, loading, empty, and error states.

From the **skypath** directory:

```bash
cd skypath
docker-compose up --build
```

- Open **http://localhost** in your browser (frontend on port 80; nginx proxies `/api` to the backend).
- Backend is also reachable at **http://localhost:8080** if needed.
