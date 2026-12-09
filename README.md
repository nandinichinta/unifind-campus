# UniFind Campus

A campus lost and found platform for students and campus staff. Students can post lost and found reports, browse/filter current listings, view AI-ranked matches with explanations, and submit private ownership claims. Staff review claims and close reports from a protected dashboard.

## Stack

- Java 17, Spring Boot 3, Spring MVC, Thymeleaf
- MySQL 8 for shared deployment; H2 file database for zero-setup local run
- Ollama local LLM for item categorization, concise report analysis, semantic match reranking, and natural-language match explanations
- HTML, CSS, vanilla JavaScript; responsive interface, no frontend build step

## Run locally

Prerequisites: Java 17+ and Maven 3.9+. MySQL and Ollama are optional for the local demo. Photos are stored locally under `uploads/` (JPEG/PNG, up to 5 MB).

```bash
cd campus-lost-found
mvn spring-boot:run
```

Visit [http://localhost:8080](http://localhost:8080). The app creates an H2 database under `data/` and seeds a few fictional reports on first launch. It works without Ollama: a local category vocabulary and explainable multi-signal matching score keep the core workflow available. H2's dev console is at `/h2-console` (`jdbc:h2:file:./data/unifind`, user `sa`, blank password).

### Turn on Ollama

Install and start Ollama, then fetch a model:

```bash
ollama pull llama3.2
ollama serve
```

The app defaults to `http://localhost:11434` and `llama3.2`. Override with `OLLAMA_URL` and `OLLAMA_MODEL`. New reports are sent to the local model for category and summary. Uploaded item photos are passed to Ollama using the default local `qwen3-vl:2b` vision model (or `OLLAMA_VISION_MODEL` override); otherwise report text analysis still works. The app also asks the model to rerank up to ten opposite-type candidate reports and explain the strongest matches; if Ollama is down, the deterministic multi-signal ranking is used. No report data is sent to a hosted AI service.

### Use MySQL

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` before starting the app. For example:

```bash
export DB_URL='jdbc:mysql://localhost:3306/unifind?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true'
export DB_USERNAME=unifind
export DB_PASSWORD='your-local-db-password'
mvn spring-boot:run
```

The JPA schema is created/updated automatically. `database/schema.sql` shows the database bootstrap if you prefer to provision it first.

### Docker Compose

```bash
cp .env.example .env
# Edit .env and set strong database and staff passwords.
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080). On macOS/Windows, the compose default points to host Ollama using `host.docker.internal`; on Linux, set `OLLAMA_URL` to a reachable host address or run Ollama in the same compose network. Without Ollama, all non-LLM features still work.

## Student workflow

1. Browse the noticeboard or submit a lost/found report with item details, location, date and campus contact email.
2. The report is categorized and summarized, then compared with opposite-type active reports using item wording, category, campus location and date. Ollama reranks the shortlist when available.
3. On a found listing, a possible owner submits distinguishing proof privately. Public item pages never show report-owner email or claim evidence.
4. Campus staff sign into `/admin`, verify the proof against the item and approve or decline the claim. Approval marks the item returned; staff can close reports individually.

The seeded staff login is `admin@campus.edu` / `unifind-admin`. Configure `ADMIN_EMAIL` and a strong `ADMIN_PASSWORD` before using outside a local demo. Staff access uses a server session; set HTTPS at the reverse proxy for deployment. Student email is collected for campus coordination, but this starter does not provide university SSO or send email notifications.

## API and pages

- `GET /` — landing page and newest reports
- `GET /items?q=&type=&category=` — searchable/filterable noticeboard
- `GET /items/{id}` — report, AI match suggestions, private claim form for found items
- `POST /report` — create a lost/found report
- `POST /items/{id}/claim` — submit an ownership claim
- `GET /admin` — staff dashboard (session protected)
- `POST /admin/login`, `POST /admin/logout` — staff session
- `POST /admin/claims/{id}` — approve or decline pending claim
- `POST /admin/items/{id}/close` — close report
- `GET /h2-console` — local-only H2 console

## Data model

`Item` stores its description, AI category/summary, incident date, campus location, report type, contact email, optional image URL, and lifecycle status (`OPEN`, `RETURNED`, `CLOSED`). `Claim` links a private claimant, contact email and ownership evidence to a found item, with a review status (`PENDING`, `APPROVED`, `DECLINED`).
