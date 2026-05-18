# OptiSQL Web

React dashboard for **[OptiSQL](../optisql-engine/README.md)** — paste SQL, run analysis, and explore optimization results.

---

## Features

- **Monaco SQL editor** with formatting (Shift+Alt+F)  
- **Optimization score** and rule-based issue cards  
- **Optimized query** panel (rule rewrite + optional AI)  
- **Execution plan** interactive tree (`EXPLAIN ANALYZE` JSON)  
- **Benchmark** comparison (original vs optimized)  
- **History** page backed by engine API  
- **Session restore** — last analysis survives navigation  

---

## Tech stack

React 18 · TypeScript · Vite · Tailwind CSS · Monaco Editor · axios · react-router

---

## Quick start

**1.** Start the engine (from `optisql-engine`):

```bash
./gradlew bootRun
```

**2.** Start the UI:

```bash
npm install
npm run dev
```

Open **http://localhost:5173**. API calls proxy to `http://localhost:8080` (see `vite.config.ts`).

---

## Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Dev server :5173 |
| `npm run build` | Production build |
| `npm run preview` | Preview production build |

---

## Architecture

Backend design, dual-database setup, and analyze pipeline:

→ **[optisql-engine/docs/ARCHITECTURE.md](../optisql-engine/docs/ARCHITECTURE.md)**

---

Part of the **OptiSQL** portfolio project by Janani K.
