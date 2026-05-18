# OptiSQL

**AI-assisted SQL analyzer for PostgreSQL / YugabyteDB** — lint queries, rewrite them with real schema metadata, visualize execution plans, benchmark improvements, and optionally optimize with a local LLM.

Built as a production-style Spring Boot service with a React dashboard. Designed to plug into the same YugabyteDB YSQL setup used by enterprise reporting apps (`mfi_reporting`, `mfi_actor`, etc.).

---

## Why this project exists

Analysts and engineers often:

- Run `SELECT *` and heavy queries without immediate feedback  
- Guess at optimizations without seeing the planner’s view  
- Lack a single tool that combines **static rules**, **schema-aware rewrites**, **EXPLAIN**, and **AI suggestions**

OptiSQL closes that gap in one analyze call.

---

## What it does (in one request)

| Output | Description |
|--------|-------------|
| **Score & issues** | Rule-based findings (SELECT *, missing LIMIT, DISTINCT, index hints) |
| **Optimized SQL** | Deterministic rewrite: expand `*` using live columns, add `LIMIT 100` |
| **AI suggestion** | Optional Ollama rewrite with validation + fallback |
| **Execution plan** | Interactive tree from `EXPLAIN (ANALYZE, FORMAT JSON)` |
| **Benchmark** | Before/after planner metrics on YugabyteDB |
| **History** | Past analyses persisted for review |

---

## Architecture at a glance

```text
optisql-web (React + Monaco)
        │  POST /api/v1/query/analyze
        ▼
optisql-engine (Spring Boot)
        │
        ├── Parse & validate (JSQLParser, read-only SELECT)
        ├── Rule engine + rewrite pipeline
        ├── AI (Ollama / Spring AI) — optional
        ├── EXPLAIN + benchmark → YugabyteDB (explain pool)
        └── History → H2 (primary JPA datasource)
```

**Dual-database by design:** H2 never holds business data; YugabyteDB is used only for EXPLAIN, benchmarks, and `information_schema` lookups — same host/port pattern as Novopay services (`127.0.0.1:5433`).

📐 **Full diagrams:** [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) · [docs/architecture.html](docs/architecture.html) (print to PDF)

---

## Tech stack

| Layer | Technologies |
|-------|----------------|
| **Backend** | Java 17, Spring Boot 3.4, Spring Data JPA, JSQLParser 5.x |
| **AI** | Spring AI, Ollama (`deepseek-coder:latest`) |
| **Databases** | H2 (history), PostgreSQL driver → YugabyteDB YSQL (EXPLAIN) |
| **Frontend** | React 18, TypeScript, Vite, Tailwind, Monaco Editor |
| **Build** | Gradle (Kotlin DSL), npm |

---

## Highlights for reviewers

- **Orchestrator pattern** — single `QueryAnalysisOrchestrator` coordinates parse, rules, rewrite, plan, AI, and benchmark  
- **Pluggable rewrite chain** — ordered `SqlRewriteStep` beans (expand `SELECT *`, default LIMIT)  
- **Schema-aware `SELECT *` expansion** — columns loaded from `information_schema` on the explain DB, not placeholders  
- **EXPLAIN uses original SQL** — avoids JSQLParser round-trip bugs on `schema.table` names  
- **Resilient AI path** — timeouts, lenient JSON parsing, validation, rule-based fallback  
- **Graceful EXPLAIN failures** — missing tables return clear codes; rest of analysis still succeeds  
- **Novopay-compatible DB config** — `novopay.platform.master.datasource.*` for local YugabyteDB  

---

## Repository layout

```text
optisql-engine/          ← this repo (API + analysis core)
optisql-web/             ← React UI (sibling project)
```

### Backend packages

```text
com.optisql/
├── controller/       REST API
├── service/          Orchestrator, history
├── parser/           JSQLParser integration
├── optimizer/rules/  Static analysis rules
├── rewrite/          SQL transformation pipeline
├── metadata/         Column lookup (information_schema)
├── plan/             EXPLAIN (ANALYZE) providers
├── analyzer/benchmark/
├── ai/               Ollama, prompts, validation
└── config/           Dual DataSource, YB binding
```

---

## Quick start

### Prerequisites

- **JDK 17+**
- **Node 18+** (for UI)
- **YugabyteDB or PostgreSQL** on `127.0.0.1:5433` (for plans/benchmarks) — optional but recommended  
- **Ollama** with `deepseek-coder:latest` — optional, for AI optimization  

### 1. Start the engine

```bash
cd optisql-engine
./gradlew bootRun
```

Default profile **`yb`** connects explain to YugabyteDB (`yugabyte` DB, `mfi_reporting` search path).

Verify connection:

```bash
curl -s http://localhost:8080/api/v1/query/explain/status | jq
```

Expect `"connected": true` and `"currentDatabase": "yugabyte"`.

### 2. Start the UI

```bash
cd optisql-web
npm install
npm run dev
```

Open **http://localhost:5173** → Dashboard → paste SQL → **Analyze Query**.

### 3. Example API call

```bash
curl -s -X POST http://localhost:8080/api/v1/query/analyze \
  -H "Content-Type: application/json" \
  -d '{"query": "SELECT * FROM mfi_actor.employee WHERE formatted_id = '\''RM001'\''"}' \
  | jq '.score, .optimizedQuery, .validationStatus'
```

### Optional: Docker Postgres (demo schema)

```bash
cd optisql-engine
docker compose up -d
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Use sample `users` / `orders` queries from the UI default template.

---

## Configuration

| Variable / property | Purpose |
|---------------------|---------|
| `NOVOPAY_DATASOURCE_HOST` | YB host (default `127.0.0.1`) |
| `NOVOPAY_DATASOURCE_PORT` | YB port (default `5433`) |
| `NOVOPAY_DATASOURCE_DB` | Database (default `yugabyte`) |
| `NOVOPAY_DATASOURCE_SCHEMA` | `search_path` schema (default `mfi_reporting`) |
| `spring.ai.ollama.base-url` | Ollama URL |
| `optisql.ai.enabled` | Toggle AI optimization |

See `src/main/resources/application.yml` and `application-yb.yml`.

---

## API reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/query/analyze` | Full analysis |
| `GET` | `/api/v1/query/history` | Recent jobs |
| `GET` | `/api/v1/query/explain/status` | Explain DB diagnostics |

---

## Tests

```bash
./gradlew test
```

Integration tests use profile `test` (explain disabled, AI off) for fast CI-friendly runs.

---

## Frontend companion

The UI lives in **`optisql-web`**: Monaco SQL editor, execution plan tree, benchmark card, analysis history, session-backed dashboard state.

---

## Author

**Janani K** — Java backend developer.

---

## License

Portfolio / educational use unless otherwise specified.
