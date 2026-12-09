# CompanyDoc Production RAG

A production-oriented, permission-aware **Retrieval-Augmented Generation (RAG)** system over company documents, built with **Java 25 + Micronaut + LangChain4j + Apache Lucene BM25 + pgvector + Ollama** on the backend and a **React + TanStack Start / Router / Query + Tailwind CSS v4** frontend with Light/Dark/System themes.

---

## Table of Contents

- [Problem Statement](#problem-statement)
- [Approaches & Architecture](#approaches--architecture)
- [Evaluation Metrics & Implementation Status](#evaluation-metrics--implementation-status)
- [Video Walkthrough](#video-walkthrough)
- [Step-by-Step Visual Workflow](#step-by-step-visual-workflow)
- [Running All Services Locally](#running-all-services-locally)
- [API Endpoints (`RagController`)](#api-endpoints-ragcontroller)
- [GitHub Pages Deployment (Garuda Linux + `gh` CLI)](#github-pages-deployment-garuda-linux--gh-cli)
- [Project Structure](#project-structure)

---

## Problem Statement

Full specification: [problem_statement.md](./problem_statement.md)

Enterprise teams store policies, financial reports, HR handbooks, and engineering runbooks across heterogeneous file formats (`.pdf`, `.docx`, `.md`, `.txt`) with strict departmental access boundaries. A naive RAG pipeline breaks in production due to fixed-size chunking splitting tables/headings, pure semantic search missing exact terms, hallucinated answers without citations, and **permission leaks** where restricted text reaches the LLM prompt.

The specification defines two core parts:

1. **Part A — Ingestion & Hybrid Retrieval Setup**
   - Ingest `.pdf`, `.docx`, `.md`, and `.txt` documents from a folder hierarchy with metadata (`doc_id`, `title`, `department`, `sensitivity`, `allowed_roles`, `last_updated`).
   - Chunk documents **by structure** (headings, sections, code fences, tables) rather than blind fixed-size token windows, preserving `headingPath` context (e.g., `Travel Policy > Meals`).
   - Default any undeclared access rule to the **most restrictive** setting (`restricted`), never `public`.
   - Combine **semantic vector search** and **BM25 keyword search** using **Reciprocal Rank Fusion (RRF)** to return the top-$K$ chunks ($K=5$).

2. **Part B — Grounded Answers, RBAC Enforcement, Tracing & CI Evals**
   - Accept `(question, userRole)` and enforce access control **inside the retrieval query** before any chunk reaches the LLM.
   - Return inline citations (`[1]`, `[2]`) mapped to `{ ref, docId, title, chunkId, excerpt }`.
   - Decline safely (`"I don't have enough information to answer that."`, `grounded: false`, `citations: []`) when evidence is missing or blocked by role permissions—without revealing that restricted documents exist.
   - Generate a unique `traceId` per answer recording stage latencies (`embedding_query`, `pgvector_search`, `bm25_search`, `rrf_fusion`, `llm_generate`).
   - Track retrieval & safety metrics (`Recall@K`, `MRR`, `Answer correctness`, `Citation accuracy`, `Faithfulness`, `Permission leak rate = 0`, `p50/p95 Latency`) via an automated CI eval gate.

---

## Approaches & Architecture

```mermaid
flowchart LR
    Docs["Company Docs\n(.pdf, .docx, .md, .txt)"] --> Loader["DocumentLoaderService\n(PDFBox / POI / Files)"]
    Loader --> Chunker["ChunkingService\n(Heading Stack & Fence-Aware)"]
    Chunker --> Embed["EmbeddingService\n(Ollama mxbai-embed-large + Cache)"]
    Embed --> PgVec["VectorStoreService\n(pgvector + RBAC Filter)"]
    Chunker --> BM25["BM25Service\n(Lucene RAMDirectory + RBAC Filter)"]

    User["User Question + userRole\n(TanStack React UI)"] --> API["RagController\n(/api/*)"]
    API --> QaEngine["QaEngineService"]
    QaEngine --> Hybrid["HybridSearchService\n(RRF: 1 / (60 + rank))"]
    PgVec --> Hybrid
    BM25 --> Hybrid
    Hybrid --> Prompt["Strict Context-Only Prompt\n+ ChatModel"]
    Prompt --> Response["QaResponse\n(answer, citations, grounded, traceId)"]
    QaEngine --> Trace["TracingService"]
```

### 1. Multi-Format Document Loading (`DocumentLoaderService`)
- Recursively walks the target folder (`Files.walk`), supporting `.pdf` (Apache PDFBox `PDFTextStripper`), `.docx` (Apache POI `XWPFDocument`, converting Word `Heading N` paragraph styles into Markdown `#` headings), `.md`, and `.txt`.
- Extracts document title metadata (PDF `PDDocumentInformation`, DOCX core properties, or filename fallback) and filesystem `lastUpdated` timestamps.

### 2. Structure-Aware Chunking (`ChunkingService`)
- Maintains a hierarchical `headingStack` (e.g., `Travel Policy > Meals`) and tracks fenced code blocks (` ``` ` / `~~~ `) so `#` comments inside code are never misclassified as headings.
- Protects Markdown tables (`| ... |`) and splits long sections only at paragraph boundaries once target chunk size (~350+ words) is reached, while prepending the heading path to aid BM25 matching.
- Normalizes missing/blank sensitivity to `"Restricted"` and null role lists to empty immutable lists (`List.of()`).

### 3. Embedding Generation & Dimension Guard (`EmbeddingService`)
- Uses LangChain4j `EmbeddingModel` (configured for local Ollama `mxbai-embed-large` in `application.properties`).
- Caches embeddings in a thread-safe `ConcurrentHashMap` and validates vector dimensions before storage so mixed dimensions never corrupt vector queries.

### 4. Pre-LLM Permission Filtering + Hybrid RRF (`VectorStoreService`, `BM25Service`, `HybridSearchService`)
- **Zero-leak RBAC filter at query time**:
  - **Vector Store**: Applies `MetadataFilterBuilder.metadataKey("allowedRoles").containsString(userRole).or(metadataKey("sensitivity").isEqualTo("public"))` directly inside `EmbeddingSearchRequest`.
  - **BM25 (Lucene)**: Combines the parsed `chunkText` query (`Occur.MUST`) with a Lucene `Occur.FILTER` clause matching `allowedRoles:userRole` OR `sensitivity:public`.
- **Reciprocal Rank Fusion (RRF)**: Fetches top $N = \max(3K, 20)$ candidates from each retriever, computes
  $$\text{RRF}(d) = \sum_{r \in \{\text{semantic}, \text{bm25}\}} \frac{1}{k + \text{rank}_r(d)} \quad (k = 60)$$
  and returns the top $K$ fused chunks.

### 5. Grounded Q&A & Citation Extraction (`QaEngineService`)
- Instructs the `ChatModel` to answer **only** from numbered context blocks (`[1]`, `[2]`, ...) and otherwise reply verbatim with `"I don't have enough information to answer that."`.
- Parses `[ref]` markers via regex (`\[(\d+)\]`) into structured `Citation` objects containing `docId`, `title`, `chunkId`, and a source `excerpt`, while flagging `grounded: false` on refusals or empty retrievals.

### 6. TanStack React Frontend (`frontend/`)
- Built with **TanStack Start**, **TanStack Router** (type-safe file routes: `/`, `/documents`, `/traces`, `/about`), **TanStack Query** (health polling, mutations, trace caching), and **Tailwind CSS v4** with a Light / Dark / System theme switcher.
- Proxies `/api/*` to Micronaut (`localhost:8080`) in development and supports static SPA deployment on GitHub Pages (`GITHUB_PAGES=true`).

---

## Evaluation Metrics & Implementation Status

The assignment rubric in [problem_statement.md](./problem_statement.md) evaluates production RAG quality across six dimensions:

| Metric | What It Checks |
| ------ | -------------- |
| **Recall@K and MRR** | Expected source document appears in the top-$K$ retrieved chunks |
| **Answer correctness** | Answer contains the expected factual claim |
| **Citation accuracy** | Citations match the expected `docId` and chunk |
| **Faithfulness** | Every claim is supported by the retrieved context |
| **Permission leak rate** | Restricted content leaks into retrieval, prompt, answer, or citations (must be `0`) |
| **Latency (p50 / p95)** | End-to-end and per-stage execution times |

**Current Repository Scope**:
- **Implemented**: Java 25 / Micronaut backend services (`DocumentLoaderService`, `ChunkingService`, `EmbeddingService`, `VectorStoreService`, `BM25Service`, `HybridSearchService`, `QaEngineService`, `TracingService`), `RagController` HTTP endpoints, `EvalQuestion` model + JUnit 5 unit tests under `src/test/java/com/llm/app/`, TanStack React UI, `run-all.sh`, and GitHub Pages workflow.
- **Pending from `problem_statement.md`**: Persistence backing for `TracingService` / `POST /api/clear`, the 30+ document sample corpus & 25+ question CI eval gate workflow, and the comparative chunking/retrieval Jupyter notebook.

---

## Video Walkthrough

Live interactive 24 fps browser screencast capturing real cursor navigation, live form input, loading states, clickable `[1]`/`[2]` citations, `intern` vs. `finance` RBAC gating on the same query, trace & health inspection, and live Light-to-Dark theme switching:

![CompanyDoc Production RAG Live Interactive Workflow](./docs/media/workflow-demo.gif)

- Download / play full H.264 MP4 screencast (1440×900, 24 fps): [docs/media/workflow-demo.mp4](./docs/media/workflow-demo.mp4)

---

## Step-by-Step Visual Workflow

### Step 1 — Ingest Documents with Department & RBAC Metadata (`/documents`)
Configure the server-side folder path, department (`Finance`), sensitivity (`confidential`), and `allowedRoles` (`finance`, `exec`), then submit `POST /api/documents`. The UI displays the loaded count, status banner, and session ingestion log.

![Step 1: Document Ingestion](./docs/media/step-1-ingest-documents.png)

### Step 2 — Ask a Policy Question with Grounded Citations (`/`)
Select the `employee` role, submit a question (`POST /api/ask`), and inspect the grounded answer with clickable `[1]` / `[2]` citation chips, source chunk excerpts, and the linked `traceId`.

![Step 2: Grounded Q&A with Citations](./docs/media/step-2-qa-grounded-citations.png)

### Step 3 — Permission-Aware Retrieval Comparison (`intern` vs `finance`)
Asking `"What was Q3 revenue and operating margin?"` as `intern` returns a safe refusal (`Ungrounded`, 0 citations), whereas switching to `finance` retrieves the confidential report and answers with `[1] fin_q3_report.pdf`.

![Step 3: RBAC Permission Comparison](./docs/media/step-3-rbac-permission-comparison.png)

### Step 4 — Inspect Request Traces & Backend Health (`/traces`)
Clicking any `traceId` chip opens `/traces?traceId=...`, displaying total latency, per-stage latency bars (`embedding_query`, `pgvector_search`, `bm25_search`, `rrf_fusion`, `llm_generate`), live `/api/health` status, and an optional API target override.

![Step 4: Traces and System Health](./docs/media/step-4-traces-and-health.png)

### Step 5 — Modern Dark Mode Q&A Workspace
Use the top-right `Light / Dark / System` segmented toggle to switch instantaneously between crisp Light mode and Obsidian Dark mode.

![Step 5: Dark Mode Q&A](./docs/media/step-5-dark-mode-qa.png)

### Step 6 — `RagController` API Reference (`/about`)
Built-in API guide documenting every endpoint, request payload, and response model exposed by `RagController.java`.

![Step 6: API Guide in Dark Mode](./docs/media/step-6-api-guide-dark.png)

---

## Running All Services Locally

Use the root orchestration script [run-all.sh](./run-all.sh) to start **Ollama**, the **Micronaut backend**, and the **TanStack frontend** together:

```bash
./run-all.sh
```

### Script Options

```bash
./run-all.sh --help
```

| Flag | Description |
| ---- | ----------- |
| `--no-ollama` | Skip auto-starting local `ollama serve` |
| `--skip-pull` | Skip pulling `mxbai-embed-large` if not already cached |
| `--with-pgvector` | Start a local `pgvector/pgvector:pg16` Docker container on port `5432` |

Once started:
- **Frontend UI**: `http://localhost:3000`
- **Backend Health**: `http://localhost:8080/api/health`
- **Ollama API**: `http://localhost:11434`
- **Logs**: `.logs/backend.log`, `.logs/frontend.log`, `.logs/ollama.log`
- Press `Ctrl+C` to stop all child services cleanly.

---

## API Endpoints (`RagController`)

All endpoints are implemented in [RagController.java](./src/main/java/com/llm/app/controller/RagController.java) under `/api`:

| Method | Path | Request Body | Response Model |
| ------ | ---- | ------------ | -------------- |
| `POST` | `/api/ask` | `{ "question": "...", "userRole": "..." }` | `QaResponse` (`question`, `userRole`, `answer`, `citations`, `grounded`, `traceId`) |
| `POST` | `/api/documents` | `{ "folderPath": "...", "department": "...", "sensitivity": "...", "allowedRoles": [...] }` | `IngestResponse` (`status`, `documentsLoaded`, `message`) |
| `GET` | `/api/health` | — | `HealthResponse` (`status`, `database`, `embeddingModel`) |
| `GET` | `/api/traces/{traceId}` | Path param `traceId` | `TraceResponse` (`traceId`, `question`, `userRole`, `answer`, `stageLatencies`, `totalLatency`) |
| `POST` | `/api/clear` | — | `IngestResponse` (`status`, `documentsLoaded`, `message`) |

---

## GitHub Pages Deployment (Garuda Linux + `gh` CLI)

A GitHub Actions workflow is included at [.github/workflows/deploy-pages.yml](./.github/workflows/deploy-pages.yml) to build the TanStack frontend as a static SPA (`GITHUB_PAGES=true`) and deploy it to GitHub Pages.

### Automated Setup on Garuda Linux

Run [scripts/setup-github-pages.sh](./scripts/setup-github-pages.sh):

```bash
./scripts/setup-github-pages.sh
```

What it does:
1. Checks for `gh` and installs `github-cli` via `sudo pacman -S --needed github-cli` (or `paru`) on Garuda/Arch Linux if missing.
2. Runs `gh auth login` if you are not yet authenticated.
3. Creates an initial commit (if needed) and creates/pushes the GitHub repository via `gh repo create`.
4. Configures GitHub Pages to deploy from GitHub Actions (`build_type=workflow`) and triggers `deploy-pages.yml`.

> **Note:** Since GitHub Pages serves static assets, point the deployed frontend to your hosted Micronaut backend either via the **API Target Override** card on the **Traces & Health** page or by passing `api_base_url` when triggering `workflow_dispatch`.

---

## Project Structure

```text
.
├── .github/workflows/deploy-pages.yml   # GitHub Pages SPA build & deploy workflow
├── docs/media/                          # Step-by-step PNGs, GIF, and MP4 walkthrough
├── frontend/                            # React + TanStack Start/Router/Query frontend
│   ├── src/components/                  # Header, Footer, ThemeToggle, HealthPill, AnswerCard
│   ├── src/lib/                         # API client, types, TanStack Query options, session store
│   ├── src/routes/                      # /, /documents, /traces, /about, __root.tsx
│   └── vite.config.ts                   # /api proxy + GitHub Pages SPA build config
├── scripts/setup-github-pages.sh        # Garuda Linux gh CLI + GitHub Pages bootstrapper
├── src/main/java/com/llm/app/           # Micronaut controller, models, services, exceptions, eval
├── src/test/java/com/llm/app/           # JUnit 5 test suite
├── problem_statement.md                 # Assignment specification & metrics rubric
└── run-all.sh                           # Start Ollama, Micronaut backend, and frontend together
```
