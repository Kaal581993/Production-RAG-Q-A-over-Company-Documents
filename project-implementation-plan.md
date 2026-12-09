# Project Implementation Plan: Production RAG Q&A over Company Documents

## Overview

Building a Production RAG (Retrieval-Augmented Generation) Q&A system over company documents using **Java + Micronaut 5.2.8** (approved alternative to Python).

The system has two parts:
- **Part A (50%)**: Ingestion pipeline — document loading, structure-aware chunking, embeddings, vector store, access control, hybrid search (BM25 + semantic + RRF)
- **Part B (50%)**: QA engine — cited answers, permission-aware retrieval, tracing, eval suite in CI

---

## Step 1: Problem Understanding & Python → Java Mapping (COMPLETE)

### Python Concept → Java + Micronaut Equivalent

| Python concept/library | Java + Micronaut equivalent |
|------------------------|----------------------------|
| `rag_pipeline.py` / `qa_engine.py` | `@Singleton` service classes in `com.llm.app` package |
| Pydantic models | Java `record` types + Micronaut Serialization (Jackson) |
| PDF/DOCX loading | Apache PDFBox (PDF), Apache POI (DOCX) — add to `build.gradle.kts` |
| ChromaDB / Pinecone / Weaviate | pgvector (already in deps via `micronaut-langchain4j-store-pgvector`) |
| OpenAI/Cohere embeddings | LangChain4j `EmbeddingModel` (Ollama or OpenAI) |
| BM25 keyword search | Apache Lucene (add to deps) or manual BM25 implementation |
| Reciprocal Rank Fusion (RRF) | Custom Java method combining ranked lists |
| LLM chat | LangChain4j `ChatModel` / `StreamingChatModel` |
| JSON output | Micronaut controller returning Java `record` types, serialized by Jackson |
| Tracing | Custom `Trace` record + logging, or OpenTelemetry |
| GitHub Actions CI | `.github/workflows/evals.yml` running `./gradlew test` |
| Jupyter notebook | Java kernel in Jupyter, or document experiments in Markdown |

### Key Design Principles

1. **Single Responsibility Principle** — Each class does one thing
2. **Dependency Injection** — Use `@Inject` and `@Singleton` so Micronaut wires services
3. **Fail-secure defaults** — Document with no access rules defaults to most restrictive (never public)
4. **Defense in depth** — Permission filtering at retrieval time, NOT after answer generation
5. **Observability** — Every answer carries a `trace_id` for debugging

---

## Step 2: High-Level Design (HLD) (COMPLETE)

### Two Pipelines

**Pipeline 1: Ingestion** (runs when documents are added/updated)
```
Documents folder → Document Loader → Chunker → Embedding Model → Vector Store + BM25 Index
```

**Pipeline 2: Query/Answer** (runs per user question)
```
User Question + Role → Permission Filter → Hybrid Search (Semantic + BM25 + RRF) → Prompt Builder → LLM → JSON Answer + Trace
```

### Golden Rule: Permission Filtering Happens FIRST

> Apply the access filter inside the retrieval query, before any text reaches the model. Filtering the finished answer is not enough.

An intern asking about Q3 revenue must get a refusal, and the refusal must not reveal that a restricted finance document exists.

### Project Structure

```
src/main/java/com/llm/app/
├── Application.java (exists)
├── controller/
│   └── RagController.java          # HTTP endpoint: POST /ask
├── service/
│   ├── DocumentLoaderService.java  # Reads PDF/DOCX/TXT from folder
│   ├── ChunkingService.java        # Structure-aware chunking by headings
│   ├── EmbeddingService.java       # LangChain4j EmbeddingModel wrapper
│   ├── VectorStoreService.java     # pgvector store & similarity search
│   ├── Bm25Service.java            # Keyword search index
│   ├── HybridSearchService.java    # RRF fusion + permission filter
│   ├── QaEngineService.java        # Orchestrates search → LLM → response
│   └── TracingService.java         # trace_id, latency, stage recording
├── model/
│   ├── DocumentChunk.java          # record: chunk + metadata + embedding
│   ├── SearchResult.java           # record: chunk + scores
│   ├── QaRequest.java              # record: question, user_role
│   ├── QaResponse.java             # record: answer, citations, grounded, trace_id
│   ├── Citation.java               # record: ref, doc_id, title, chunk_id, excerpt
│   └── Trace.java                  # record: full trace details
└── eval/
    ├── EvalQuestion.java           # record: question, expected_doc_id, etc.
    └── EvalSuite.java              # runs 25+ questions, computes metrics
```

### Micronaut Patterns

| Pattern | Purpose | Annotation |
|---------|---------|------------|
| Singleton service | One instance shared | `@Singleton` |
| Dependency injection | Micronaut wires services | `@Inject` in constructor |
| HTTP controller | Exposes `/ask` endpoint | `@Controller`, `@Post("/ask")` |
| JSON serialization | Java records → JSON | Jackson (Micronaut Serialization) |
| Input validation | Ensure question + role provided | `@Validated`, Jakarta constraints |
| Configuration | Embedding model, top K, thresholds | `application.properties` |

### Data Flow Example

User asks: `"What is the daily meal limit when travelling?"` with role `"employee"`

1. **Permission filter**: Build filter `allowed_roles contains 'employee' OR sensitivity = 'public'`
2. **Semantic search**: Embed question → search pgvector → top 20 chunks with scores
3. **BM25 search**: Keyword search → top 20 chunks with scores
4. **RRF fusion**: Combine rankings → top 5 chunks
5. **Prompt**: "Answer using only this context. Cite with [1], [2]. If unsupported, say 'I don't have enough information.'"
6. **LLM**: Generates answer with citation markers
7. **Response**: JSON with answer, citations array, grounded=true, trace_id

---

## Step 3: Low-Level Design (LLD) — IN PROGRESS

ge---

## Appendix A: Micronaut Service Implementation — Step by Step

### 1. @Singleton Service

A `@Singleton` means Micronaut creates exactly ONE instance of the class and reuses it everywhere. This is like a module-level object in Python.

```java
package com.llm.app.service;

import jakarta.inject.Singleton;

@Singleton
public class DocumentLoaderService {
    
    public DocumentLoaderService() {
        // Constructor runs once when Micronaut starts
    }
    
    public List<RawDocument> loadDocuments(Path folder) {
        // Your implementation here
    }
}
```

**Key rule:** Don't use `new DocumentLoaderService()` anywhere. Let Micronaut create it and inject it.

### 2. @Inject Dependency Injection

`@Inject` in a constructor tells Micronaut: "When you create this class, automatically pass in the other services it needs."

```java
package com.llm.app.service;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class HybridSearchService {
    
    private final VectorStoreService vectorStore;
    private final Bm25Service bm25;
    
    @Inject
    public HybridSearchService(VectorStoreService vectorStore, Bm25Service bm25) {
        this.vectorStore = vectorStore;
        this.bm25 = bm25;
    }
    
    public List<SearchResult> search(String query, String userRole, int k) {
        // Micronaut has already injected vectorStore and bm25
    }
}
```

**How it works:** Micronaut scans all `@Singleton` classes, sees that `HybridSearchService` needs `VectorStoreService` and `Bm25Service`, creates those first, then passes them to the constructor.

### 3. @Controller + @Post("/ask")

```java
package com.llm.app.controller;

import com.llm.app.model.QaRequest;
import com.llm.app.model.QaResponse;
import com.llm.app.service.QaEngineService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import jakarta.inject.Inject;
import jakarta.validation.Valid;

@Controller("/api")
public class RagController {
    
    private final QaEngineService qaEngine;
    
    @Inject
    public RagController(QaEngineService qaEngine) {
        this.qaEngine = qaEngine;
    }
    
    @Post("/ask")
    public QaResponse ask(@Valid QaRequest request) {
        return qaEngine.answer(request);
    }
}
```

- `@Controller("/api")` — base path for all endpoints in this class
- `@Post("/ask")` — handles POST to `/api/ask`
- `@Valid QaRequest` — Micronaut automatically deserializes JSON body into the `QaRequest` record and validates it
- Return value is automatically serialized to JSON by Jackson

### 4. JSON Serialization (Java Records → JSON)

Micronaut uses Jackson (via `micronaut-serde-jackson`) to serialize Java `record` types to JSON automatically. A record like:

```java
public record QaResponse(String question, String answer, boolean grounded) {}
```

Becomes:
```json
{"question": "...", "answer": "...", "grounded": true}
```

No extra annotations needed on the record.

### 5. Input Validation (@Validated + Jakarta Constraints)

Add constraints to your request record:

```java
public record QaRequest(
    @NotBlank(message = "question is required") String question,
    @NotBlank(message = "user_role is required") String userRole
) {}
```

And annotate the controller or service with `@Validated`:

```java
@Validated
@Controller("/api")
public class RagController { ... }
```

Micronaut will return 400 Bad Request if validation fails.

### 6. Configuration (application.properties)

Add to `src/main/resources/application.properties`:

```properties
# RAG configuration
rag.embedding.model=ollama:mxbai-embed-large
rag.top-k=5
rag.rrf-k=60
rag.permission.default=restricted
```

Read them in a service with `@Value`:

```java
@Singleton
public class HybridSearchService {
    
    @Value("${rag.top-k:5}")
    private int topK;
    
    @Value("${rag.rrf-k:60}")
    private int rrfK;
}
```

---

## Appendix B: Permission Filter in HybridSearchService

### The Core Principle

**Filter BEFORE retrieval, not after.** The permission filter must be part of the database query, so restricted chunks never leave the vector store.

### How It Works

1. **Build the filter from user_role:**
   - Each chunk has `allowed_roles` (e.g., `["finance", "exec"]`) and `sensitivity` (e.g., `"restricted"`)
   - A user with role `"employee"` can see chunks where `allowed_roles` contains `"employee"` OR `sensitivity = "public"`
   - A user with role `"intern"` can only see `sensitivity = "public"` chunks
   - A user with role `"finance"` can see chunks where `allowed_roles` contains `"finance"` OR `sensitivity = "public"`

2. **Apply in vector search (pgvector SQL):**
   ```sql
   SELECT chunk_id, chunk_text, embedding <-> ? AS distance
   FROM document_chunks
   WHERE allowed_roles @> ARRAY[?::varchar]  -- user's role is in allowed_roles
      OR sensitivity = 'public'
   ORDER BY embedding <-> ?
   LIMIT 20
   ```

3. **Apply in BM25 search:**
   - Same filter applied to the keyword index before ranking

4. **RRF fusion happens AFTER filtering:**
   - Both semantic and BM25 return only permitted chunks
   - RRF combines the filtered rankings
   - Top K=5 returned

### Why This Matters

If you filter AFTER retrieval:
- Restricted text enters the LLM's context window
- The LLM might reference restricted info in its answer
- You'd have to scrub the answer, which is error-prone

If you filter BEFORE retrieval:
- Restricted chunks never reach the LLM
- The LLM genuinely doesn't know the restricted info exists
- An intern asking about Q3 revenue gets "I don't have enough information" — same as if the document didn't exist

---

## Appendix C: RRF (Reciprocal Rank Fusion) — How It Combines Semantic and Keyword Scores

### The Problem

Semantic search and keyword search return different rankings:
- Semantic: [chunk A (0.95), chunk B (0.87), chunk C (0.82), ...]
- BM25: [chunk D (12.5), chunk A (11.2), chunk E (10.8), ...]

How do you combine them into one list? You could use weighted averaging, but you'd need to tune weights.

### RRF Solution

RRF doesn't use raw scores — it uses **ranks** (positions). For each chunk that appears in either list:

```
RRF_score = 1 / (k + rank_semantic) + 1 / (k + rank_keyword)
```

Where:
- `k` = constant (typically 60) — controls how much weight to give to top ranks
- `rank_semantic` = position in semantic results (1, 2, 3...) or 0 if not present
- `rank_keyword` = position in BM25 results (1, 2, 3...) or 0 if not present

### Example

| Chunk | Semantic Rank | BM25 Rank | RRF Score (k=60) |
|-------|--------------|-----------|------------------|
| A | 1 | 2 | 1/61 + 1/62 = 0.0325 |
| B | 2 | — | 1/62 + 0 = 0.0161 |
| D | — | 1 | 0 + 1/61 = 0.0164 |
| C | 3 | — | 1/63 + 0 = 0.0159 |
| E | — | 3 | 0 + 1/63 = 0.0159 |

**Result:** Chunk A ranks highest because it appears in both lists. Chunks appearing in only one list get lower scores.

### Implementation Steps

1. Get top N (e.g., 20) from semantic search → map chunk_id → rank
2. Get top N (e.g., 20) from BM25 search → map chunk_id → rank
3. Collect all unique chunk_ids from both lists
4. For each chunk_id, compute RRF score using the formula
5. Sort by RRF score descending
6. Return top K=5

### Why RRF Is Good

- No weight tuning needed
- A chunk that ranks high in BOTH searches gets boosted
- Simple to implement and explain
- Works well in practice for hybrid search

---

## Appendix D: LangChain4j Integration with Micronaut

### What LangChain4j Provides

LangChain4j is the Java equivalent of LangChain (Python). It provides:

| Component | Purpose |
|-----------|---------|
| `EmbeddingModel` | Converts text to vectors (embeddings) |
| `ChatModel` / `StreamingChatModel` | Sends messages to an LLM, gets responses |
| `EmbeddingStore` | Stores and searches vectors |
| `ToolCalling` | Connects LLM to external tools (MCP, APIs) |

### Micronaut Integration

Your `build.gradle.kts` already includes:
- `micronaut-langchain4j-openai` — OpenAI chat + embeddings
- `micronaut-langchain4j-ollama` — Ollama (local, free) chat + embeddings
- `micronaut-langchain4j-store-pgvector` — pgvector embedding store
- `micronaut-langchain4j-agentic` — agentic capabilities

### How to Use EmbeddingModel

```java
@Singleton
public class EmbeddingService {
    
    private final EmbeddingModel embeddingModel;
    
    @Inject
    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }
    
    public double[] embed(String text) {
        Embedding embedding = embeddingModel.embed(text);
        return embedding.vector(); // double[]
    }
}
```

Micronaut auto-configures the `EmbeddingModel` bean based on `application.properties`:
```properties
# For Ollama (local, free)
langchain4j.ollama.base-url=http://localhost:11434
langchain4j.ollama.embed-model=mxbai-embed-large

# Or for OpenAI
langchain4j.openai.api-key=your-key
langchain4j.openai.chat-model=gpt-3.5-turbo
```

### How to Use ChatModel for QA

```java
@Singleton
public class QaEngineService {
    
    private final ChatModel chatModel;
    
    @Inject
    public QaEngineService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    
    public String generateAnswer(String prompt) {
        String response = chatModel.chat(prompt);
        return response;
    }
}
```

### Key Difference from Python LangChain

In Python LangChain, you chain components with `|` operator. In LangChain4j + Micronaut, you use Java method calls and dependency injection. The concepts are the same (embeddings, vector store, chat model), but the syntax is Java-native.

---

## Step 3: Low-Level Design (LLD) — IN PROGRESS

### Core Domain Records (immutable data carriers)

```java
// DocumentChunk — one chunk of a document with all metadata
record DocumentChunk(
    String chunkId,        // unique id like "hr_travel_policy:4"
    String docId,          // stable identifier for citations
    String title,          // human-readable source name
    String department,     // Finance, HR, Engineering, Legal, IT
    String sensitivity,    // Public, Internal, Confidential, Restricted
    List<String> allowedRoles, // roles that may read this chunk
    String lastUpdated,    // document date
    String headingPath,    // e.g., "Travel Policy > Meals"
    String chunkText,      // the actual text content
    double[] embedding     // vector embedding
)

// SearchResult — a chunk with its search scores
record SearchResult(
    DocumentChunk chunk,
    double semanticScore,
    double keywordScore,
    double fusedScore
)

// QaRequest — input to the QA engine
record QaRequest(String question, String userRole)

// Citation — a cited source in the answer
record Citation(
    int ref,
    String docId,
    String title,
    String chunkId,
    String excerpt
)

// QaResponse — the JSON output format
record QaResponse(
    String question,
    String userRole,
    String answer,
    List<Citation> citations,
    boolean grounded,
    String traceId
)

// Trace — full trace record for debugging
record Trace(
    String traceId,
    String question,
    String userRole,
    List<String> accessFilters,
    List<SearchResult> retrievedChunks,
    String prompt,
    String answer,
    List<Citation> citations,
    long latencyMs,
    Map<String, Long> stageLatencies
)

// EvalQuestion — one eval test case
record EvalQuestion(
    String question,
    String userRole,
    String expectedDocId,
    String expectedAnswer,
    boolean isPermissionTrap,
    boolean isUnanswerable
)
```

### Service Classes (@Singleton, @Inject)

| Service | Responsibility | Key Methods |
|---------|---------------|-------------|
| `DocumentLoaderService` | Read PDF/DOCX/TXT from folder, extract text + metadata | `loadDocuments(Path folder) → List<RawDocument>` |
| `ChunkingService` | Structure-aware chunking by headings/sections/tables | `chunk(RawDocument) → List<DocumentChunk>` |
| `EmbeddingService` | Wrap LangChain4j EmbeddingModel, text → vector | `embed(String text) → double[]` |
| `VectorStoreService` | pgvector store & similarity search | `store(List<DocumentChunk>)`, `search(double[] queryVector, filter) → List<SearchResult>` |
| `Bm25Service` | BM25 keyword index | `index(List<DocumentChunk>)`, `search(String query, filter) → List<SearchResult>` |
| `HybridSearchService` | RRF fusion + permission filter | `search(String query, String userRole, int k) → List<SearchResult>` |
| `QaEngineService` | Orchestrate: search → prompt → LLM → response | `answer(QaRequest) → QaResponse` |
| `TracingService` | trace_id, latency, stage recording | `startTrace()`, `recordStage()`, `finishTrace()` → `Trace` |

### Controller

| Controller | Responsibility | Endpoint |
|------------|---------------|----------|
| `RagController` | Accept QA request, delegate to QaEngineService, return JSON | `POST /ask` |

### Eval Classes

| Class | Responsibility |
|-------|---------------|
| `EvalSuite` | Run 25+ questions, compute metrics (recall@K, MRR, correctness, faithfulness, permission leak rate, latency) |
| `EvalRunner` | JUnit test that runs EvalSuite and asserts thresholds |

---

## Step 4-10: Remaining Steps (PENDING)

- Step 4: Part A — Build ingestion pipeline
- Step 5: Part A — Build hybrid search (BM25 + semantic + RRF)
- Step 6: Part B — Build QA engine (cited answers, permissions, tracing)
- Step 7: Part B — Build eval suite (25+ questions, metrics, CI)
- Step 8: Create dataset (30+ documents, 4+ departments, access rules)
- Step 9: Create Jupyter notebook experiments
- Step 10: Interview preparation

---

## Next Immediate Action

Proceed to Step 3 implementation: Define the Java record types and service interfaces. Start with the model package (records), then create service skeletons with `@Singleton` and `@Inject`.

---

# APPENDIX: Complete Implementation Guide & Core Java Primer

## A. Completed vs Pending Inventory

### COMPLETED (Foundation in place)

| Item | File | Status | Notes |
|------|------|--------|-------|
| Project scaffold | `build.gradle.kts`, `settings.gradle.kts`, `micronaut-cli.yml` | Done | Micronaut 5.2.8, Java 25, Gradle |
| Application entry point | `src/main/java/com/llm/app/Application.java` | Done | Standard Micronaut main class |
| Configuration | `src/main/resources/application.properties` | Done | RAG config, Ollama/OpenAI settings |
| Model: QaRequest | `src/main/java/com/llm/app/model/QaRequest.java` | Done | Record with `@NotBlank` validation |
| Model: QaResponse | `src/main/java/com/llm/app/model/QaResponse.java` | Done | Record matching required JSON output |
| Model: DocumentChunk | `src/main/java/com/llm/app/model/DocumentChunk.java` | Done | Record with all metadata fields |
| Model: SearchResult | `src/main/java/com/llm/app/model/SearchResult.java` | Done | Record with chunk + 3 score types |
| Model: RawDocument | `src/main/java/com/llm/app/model/RawDocument.java` | Done | Record for loaded documents |
| Model: Citation | `src/main/java/com/llm/app/model/Citation.java` | Done | Record for answer citations |
| Model: Trace | `src/main/java/com/llm/app/model/Trace.java` | Done | Record for full trace details |
| Model: EvalQuestion | `src/main/java/com/llm/app/eval/EvalQuestion.java` | Done | Record for eval test cases |
| Service: EmbeddingService | `src/main/java/com/llm/app/service/EmbeddingService.java` | Partial | `embed()` method defined, needs implementation |
| Service: ChunkingService | `src/main/java/com/llm/app/service/ChunkingService.java` | Partial | Line-based chunking, needs structure-aware logic |
| Service: DocumentLoaderService | `src/main/java/com/llm/app/service/DocumentLoaderService.java` | Partial | Loads txt/md only, needs PDF/DOCX |
| Service: QaEngineService | `src/main/java/com/llm/app/service/QaEngineService.java` | Partial | `generateAnswer()` defined, needs full orchestration |
| Service: HybridSearchService | `src/main/java/com/llm/app/service/HybridSearchService.java` | Partial | Structure defined, `search()` returns null |
| Controller: RagController | `src/main/java/com/llm/app/controller/RagController.java` | Partial | Placeholder "Hello World", wrong generic type |
| Service: BM25Service | `src/main/java/com/llm/app/service/BM25Service.java` | Empty | Class declared, no methods |
| Service: VectorStoreService | `src/main/java/com/llm/app/service/VectorStoreService.java` | Empty | Class declared, no methods |
| Service: TracingService | `src/main/java/com/llm/app/service/TracingService.java` | Empty | Class declared, no methods |
| HLD (High-Level Design) | `project-implementation-plan.md` Steps 1-2 | Done | Two pipelines, data flow, Micronaut patterns |
| LLD (Low-Level Design) | `project-implementation-plan.md` Step 3 | Partial | Records defined, service table defined |
| Appendices A-D | `project-implementation-plan.md` | Done | Singleton, DI, Controller, Permission filter, RRF, LangChain4j |

### PENDING (Must be implemented for full score)

| Step | Item | File(s) | Weight | Why It Matters |
|------|------|---------|--------|----------------|
| 4 | Part A — Ingestion pipeline: PDF/DOCX loading, structure-aware chunking, embeddings, vector store | `DocumentLoaderService`, `ChunkingService`, `EmbeddingService`, `VectorStoreService` | 25% | Without ingestion, nothing can be searched |
| 5 | Part A — Hybrid search: BM25 index, RRF fusion, permission filter | `BM25Service`, `HybridSearchService` | 25% | Core retrieval quality; permission filter prevents leaks |
| 6 | Part B — QA engine: cited answers, permission-aware retrieval, tracing | `QaEngineService`, `RagController`, `TracingService` | 25% | Produces the JSON answer with citations and trace_id |
| 7 | Part B — Eval suite: 25+ questions, metrics, CI workflow | `EvalSuite`, `EvalRunner`, `.github/workflows/evals.yml` | 15% | Proves quality; CI gate prevents regressions |
| 8 | Dataset: 30+ documents, 4+ departments, access rules | `src/main/resources/documents/` | 10% | Required for testing and demo |
| 9 | Jupyter notebook experiments | `notebooks/` | 5% | Shows you compared chunking/search strategies |
| 10 | Interview preparation | N/A | N/A | Your Friday morning assessment |

---

## B. Core Java Programming Concepts Primer

This section explains the Java concepts you will use, answering **what, why, when, and how** for each. You are new to programming, so these are explained from first principles.

### B.1. What Is a Java `record`?

**What:** A `record` is a special kind of class in Java (introduced in Java 14, finalized in Java 16) that acts as a transparent carrier for immutable data. It is like a Python `dataclass` or a TypeScript interface with values.

```java
public record QaRequest(
    String question,
    String userRole
) {}
```

**Why:** In this project, records carry data between services without any business logic. They are immutable (cannot be changed after creation), which prevents bugs where one service accidentally modifies data another service is using.

**When:** Use a record whenever you need to group related pieces of data together and pass them between methods or classes. All our models (`QaRequest`, `QaResponse`, `DocumentChunk`, `SearchResult`, `Citation`, `Trace`, `EvalQuestion`) are records.

**How:**
1. Declare with `record` keyword instead of `class`
2. List all fields in the parentheses (called the "component list")
3. Java automatically generates: constructor, getters (named after the field, no `get` prefix), `equals()`, `hashCode()`, `toString()`
4. You cannot add instance fields, but you can add methods

**Key difference from Python:** In Python, you can add attributes to an object at any time. In Java, a record's fields are fixed at compile time. This is a safety feature — it catches typos early.

---

### B.2. What Is `@Singleton`?

**What:** `@Singleton` is a Micronaut annotation that tells the framework: "Create exactly one instance of this class and reuse it everywhere it is needed."

```java
@Singleton
public class EmbeddingService {
    // ...
}
```

**Why:** Creating objects is expensive. Services like `EmbeddingService`, `VectorStoreService`, and `QaEngineService` should be created once when the application starts and shared. This is like a module-level variable in Python, but managed by the framework.

**When:** Use `@Singleton` on any class that holds shared state or expensive resources (database connections, model clients, search indexes). Do NOT use it on classes that hold per-request data (like `QaRequest`).

**How:**
1. Add `@Singleton` to the class declaration
2. Do NOT use `new` to create instances — let Micronaut create them
3. Micronaut creates the singleton when the application starts

**Common beginner mistake:** Writing `new EmbeddingService()` in another class. This bypasses Micronaut and means dependency injection won't work. Always let Micronaut inject the singleton.

---

### B.3. What Is `@Inject` (Dependency Injection)?

**What:** `@Inject` tells Micronaut: "When you create this class, automatically find and pass in the other services it needs as constructor parameters."

```java
@Singleton
public class HybridSearchService {
    private final VectorStoreService vectorStore;
    private final BM25Service bm25;

    @Inject
    public HybridSearchService(VectorStoreService vectorStore, BM25Service bm25) {
        this.vectorStore = vectorStore;
        this.bm25 = bm25;
    }
}
```

**Why:** Instead of your class creating its own dependencies (`new VectorStoreService()`), Micronaut creates them and "injects" them. This makes your code:
- **Testable:** You can pass mock services in tests
- **Flexible:** You can swap implementations without changing the class
- **Decoupled:** Your class doesn't need to know how to create its dependencies

**When:** Use `@Inject` on constructors of any `@Singleton` service that needs other services.

**How:**
1. Declare fields as `private final` (immutable references)
2. Add `@Inject` to the constructor
3. List the dependencies as constructor parameters
4. Assign them to fields with `this.field = parameter`

**Micronaut's role:** Micronaut scans all `@Singleton` classes at startup, builds a dependency graph, creates objects in the right order, and passes them to constructors.

---

### B.4. What Is `@Controller` and `@Post`?

**What:** `@Controller` marks a class as an HTTP endpoint handler. `@Post("/ask")` marks a method to handle HTTP POST requests to that path.

```java
@Controller("/api")
public class RagController {
    @Post("/ask")
    public QaResponse ask(@Valid QaRequest request) {
        return qaEngine.answer(request);
    }
}
```

**Why:** This exposes your Java logic as a web API. The controller receives JSON from HTTP, converts it to Java objects, calls your service, and converts the result back to JSON.

**When:** Use `@Controller` for classes that handle HTTP requests. Use `@Post` for methods that create or process data (like asking a question).

**How:**
1. Add `@Controller("/base-path")` to the class
2. Add `@Post("/path")` to individual methods
3. Method parameters annotated with `@Valid` are automatically deserialized from JSON
4. The return value is automatically serialized to JSON

**The request flow:** HTTP request → Micronaut deserializes JSON to `QaRequest` → validation runs → controller method called → service called → result serialized to JSON → HTTP response

---

### B.5. What Is `final`?

**What:** The `final` keyword means "cannot be changed." Applied to a variable, it means the reference cannot be reassigned. Applied to a class, it means it cannot be extended. Applied to a method, it cannot be overridden.

```java
private final VectorStoreService vectorStore;  // reference cannot change
```

**Why:** `final` makes your code more predictable. Once a field is assigned, it always points to the same object. This is important for thread safety and for reasoning about code.

**When:** Use `final` on:
- Service fields (they are set once in constructor, never changed)
- Local variables that don't need reassignment
- Classes that should not be extended

**How:** Add `final` before the type in field declarations.

---

### B.6. What Is `List<T>` and `ArrayList`?

**What:** `List` is an interface (a contract) that represents an ordered collection. `ArrayList` is the most common implementation — a resizable array.

```java
List<DocumentChunk> chunks = new ArrayList<>();
chunks.add(someChunk);
```

**Why:** You need to store multiple chunks, search results, or citations. `List` lets you add, remove, and access elements by index.

**When:** Use `List` whenever you have a variable number of items of the same type.

**How:**
1. Declare the variable as `List<Type>` (program to the interface)
2. Create with `new ArrayList<>()`
3. Use `.add()` to add, `.get(i)` to access by index, `.size()` for count
4. Use enhanced for-loop: `for (Type item : list) { ... }`

**Java vs Python:** In Python, `list` is both the interface and implementation. In Java, `List` is the interface and `ArrayList` is one implementation. You declare as `List` but instantiate as `ArrayList`.

---

### B.7. What Is `Map<K, V>`?

**What:** A `Map` stores key-value pairs. You look up a value by its key.

```java
Map<String, Long> stageLatencies = new HashMap<>();
stageLatencies.put("embedding", 150L);
long latency = stageLatencies.get("embedding");
```

**Why:** The `Trace` record uses `Map<String, Long>` to store latency for each pipeline stage. You need to associate stage names with timing values.

**When:** Use `Map` when you need to look up values by a meaningful key, not by position.

**How:**
1. Declare as `Map<KeyType, ValueType>`
2. Create with `new HashMap<>()`
3. Use `.put(key, value)` to store, `.get(key)` to retrieve
4. Use `.containsKey(key)` to check existence

---

### B.8. What Is `double[]` (Primitive Array)?

**What:** `double[]` is an array of primitive `double` values. It is used for embeddings (vectors).

```java
double[] embedding = new double[384];  // 384-dimensional vector
double value = embedding[0];
```

**Why:** Embeddings are fixed-size arrays of floating-point numbers. Java arrays are more memory-efficient than `List<Double>` for numeric data.

**When:** Use `double[]` for embeddings, vectors, or any fixed-size numeric sequence.

**How:**
1. Create with `new double[size]`
2. Access with `array[index]` (0-based)
3. Arrays have fixed size — cannot grow or shrink

---

### B.9. What Is `String`?

**What:** `String` is a class in Java that represents text. Strings are immutable — once created, they cannot be changed.

```java
String question = "What is the travel policy?";
String headingPath = "Travel Policy > Meals";
```

**Why:** All text data in your application (questions, answers, document content, headings) is represented as `String`.

**When:** Use `String` for all text data.

**How:**
1. Create with double quotes: `"hello"`
2. Concatenate with `+`: `"Hello " + name`
3. Compare with `.equals()`, not `==` (this is a common beginner bug!)
4. Check empty with `.isEmpty()` or `.isBlank()`

**Critical beginner note:** Never use `==` to compare strings. `==` checks if two references point to the same object, not if they have the same text. Always use `.equals()`.

---

### B.10. What Is `try-catch` (Exception Handling)?

**What:** `try-catch` handles errors that occur at runtime. If code in the `try` block throws an exception, execution jumps to the `catch` block.

```java
try {
    String content = Files.readString(path);
} catch (Exception e) {
    // log and skip
}
```

**Why:** File I/O, network calls, and model invocations can fail. You need to handle failures gracefully instead of crashing the application.

**When:** Wrap any operation that might fail (file reading, database queries, LLM calls) in `try-catch`.

**How:**
1. Put risky code in `try` block
2. Catch specific exceptions or `Exception` for all
3. Log the error and decide: skip, retry, or rethrow

**Java vs Python:** Java uses `try-catch` instead of Python's `try-except`. Java also has "checked exceptions" that the compiler forces you to handle.

---

### B.11. What Is `var` (Local Variable Type Inference)?

**What:** `var` lets Java infer the type of a local variable from its initialization.

```java
var chunks = new ArrayList<DocumentChunk>();  // Java knows it's ArrayList<DocumentChunk>
var score = 0.0;  // Java knows it's double
```

**Why:** Reduces verbosity. You don't need to repeat the type on both sides of the assignment.

**When:** Use `var` for local variables where the type is obvious from the right-hand side. Do NOT use for fields or return types.

**How:** Replace `Type name = value;` with `var name = value;`

---

### B.12. What Is the Enhanced For-Loop?

**What:** The enhanced for-loop (also called "for-each") iterates over collections without managing an index.

```java
for (DocumentChunk chunk : chunks) {
    System.out.println(chunk.chunkText());
}
```

**Why:** Simpler and less error-prone than traditional `for (int i = 0; i < list.size(); i++)`.

**When:** Use when you need to process every element of a collection and don't need the index.

**How:** `for (Type element : collection) { ... }`

---

### B.13. What Is `Path` and `Files`?

**What:** `Path` represents a file system path. `Files` provides static methods for file operations (reading, writing, walking directories).

```java
Path folder = Path.of("src/main/resources/documents");
try (Stream<Path> paths = Files.walk(folder)) {
    paths.filter(Files::isRegularFile).forEach(path -> {
        String content = Files.readString(path);
    });
}
```

**Why:** You need to read documents from a folder during ingestion.

**When:** Use `Files.walk()` to recursively find files, `Files.readString()` to read text files.

**How:**
1. `Path.of("folder/path")` creates a Path
2. `Files.walk(path)` returns a Stream of all files/folders under path
3. `Files.isRegularFile(path)` filters to only files (not directories)
4. `Files.readString(path)` reads entire file content as String

**Important:** `Files.walk()` returns a `Stream` that must be closed. Use try-with-resources: `try (Stream<Path> paths = Files.walk(folder)) { ... }`

---

### B.14. What Is `Stream`?

**What:** A `Stream` is a sequence of elements that supports functional-style operations like `filter`, `map`, `forEach`.

```java
paths.filter(Files::isRegularFile)
     .forEach(path -> { ... });
```

**Why:** Streams let you process collections declaratively (what to do, not how to loop).

**When:** Use streams for filtering, transforming, or processing collections of data.

**How:**
1. `.filter(predicate)` — keeps elements matching a condition
2. `.map(function)` — transforms each element
3. `.forEach(action)` — performs an action on each element
4. `.collect(Collectors.toList())` — converts stream back to List

---

### B.15. What Is `switch` Expression?

**What:** A `switch` expression chooses one of several code blocks based on a value.

```java
String sensitivity = switch (docType) {
    case "pdf" -> "confidential";
    case "txt" -> "public";
    default -> "restricted";
};
```

**Why:** Clean way to handle multiple cases. In Java 14+, switch can be an expression that returns a value.

**When:** Use when you have one variable with several possible values and different behavior for each.

**How:** `switch (variable) { case value1 -> result1; case value2 -> result2; default -> defaultResult; }`

---

## C. Stepwise Implementation Guide — Part A: Ingestion Pipeline

**Goal:** Turn a folder of company documents into a searchable, access-controlled index.

### Step C.1: Complete DocumentLoaderService

**What to do:** Extend the existing `DocumentLoaderService` to load PDF, DOCX, TXT, and MD files.

**How (step by step):**
1. Add Apache PDFBox and Apache POI dependencies to `build.gradle.kts`
2. In `loadDocuments()`, check file extension and route to the right loader:
   - `.txt` or `.md` → `Files.readString()` (already works)
   - `.pdf` → Use PDFBox `PDDocument` to extract text
   - `.docx` → Use Apache POI `XWPFDocument` to extract text
3. For each file, create a `RawDocument` with: fileName, filePath, content, title (from filename), fileType
4. Return `List<RawDocument>`

**Core Java concepts used:** `Path`, `Files`, `try-catch`, `switch` expression, `List`, `ArrayList`

**Why:** You cannot search documents you haven't loaded. This is the entry point of the ingestion pipeline.

**When:** Run this once when documents are added or updated (not on every question).

---

### Step C.2: Complete ChunkingService (Structure-Aware)

**What to do:** Implement structure-aware chunking that keeps headings, sections, and tables intact.

**How (step by step):**
1. Parse the document content line by line
2. Detect heading lines (lines starting with `#` for Markdown, or use PDF/DOCX structure)
3. Maintain a "heading stack" — when you see a heading, push it onto the stack; the heading path is `stack.join(" > ")`
4. Accumulate non-heading lines into the current chunk
5. When a new heading is encountered, save the current chunk with its heading path, then start a new chunk
6. Each chunk gets: chunkId (`docId:sequenceNumber`), docId, title, department, sensitivity, allowedRoles, lastUpdated, headingPath, chunkText
7. Return `List<DocumentChunk>` (embedding field can be null initially — filled in next step)

**Core Java concepts used:** `String.split()`, `StringBuilder`, `ArrayList`, `String.join()`, `for` loop, `if-else`, `record`

**Why:** Fixed-size chunking cuts sentences in half. Structure-aware chunking keeps related text together, which improves retrieval quality.

**When:** Run after loading documents, before generating embeddings.

**Key design decision:** Chunk size — too small loses context, too large dilutes semantic meaning. Aim for 300-500 words per chunk.

---

### Step C.3: Complete EmbeddingService

**What to do:** Implement the `embed()` method that converts text to a vector using LangChain4j.

**How (step by step):**
1. The `EmbeddingModel` is already injected via constructor
2. Call `embeddingModel.embed(text)` which returns an `Embedding` object
3. Call `.content()` or `.vector()` on the Embedding to get `double[]`
4. Return the `double[]`

**Core Java concepts used:** Method call, return value, `double[]`

**Why:** Embeddings convert text to numbers so the vector store can find semantically similar chunks.

**When:** Run on every chunk during ingestion, and on the question during query time.

**Note:** The existing code has `embedding.vectorAsDoubleArray()` but LangChain4j's `Embedding` class may use `.vector()` instead. Check the actual API.

---

### Step C.4: Complete VectorStoreService

**What to do:** Implement pgvector storage and similarity search.

**How (step by step):**
1. Use the `micronaut-langchain4j-store-pgvector` dependency already in `build.gradle.kts`
2. Create a table `document_chunks` with columns: chunk_id, doc_id, title, department, sensitivity, allowed_roles, last_updated, heading_path, chunk_text, embedding (vector type)
3. `store(List<DocumentChunk>)` — insert each chunk with its embedding into pgvector
4. `search(double[] queryVector, String userRole, int limit)` — query pgvector with cosine similarity, apply permission filter in SQL
5. Return `List<SearchResult>` with semantic scores

**Core Java concepts used:** JDBC, SQL, `List`, `double`, `try-catch-with-resources`

**Why:** pgvector stores embeddings and enables fast similarity search. The permission filter in SQL ensures restricted chunks never leave the database.

**When:** Store during ingestion. Search during query time.

**SQL pattern:**
```sql
SELECT chunk_id, chunk_text, embedding <=> ? AS distance
FROM document_chunks
WHERE allowed_roles @> ARRAY[?::varchar] OR sensitivity = 'public'
ORDER BY embedding <=> ?
LIMIT 20
```

---

### Step C.5: Complete BM25Service

**What to do:** Implement BM25 keyword search index.

**How (step by step):**
1. Use Apache Lucene (add to `build.gradle.kts`) or implement a simple BM25 from scratch
2. `index(List<DocumentChunk>)` — add all chunk texts to the BM25 index with their metadata
3. `search(String query, String userRole, int limit)` — keyword search with permission filter, return top results with scores
4. Return `List<SearchResult>` with keyword scores

**Core Java concepts used:** `Map`, `List`, `String`, `double`

**Why:** BM25 finds exact keyword matches that semantic search might miss (e.g., specific product names, acronyms).

**When:** Index during ingestion. Search during query time.

**BM25 formula (conceptual):** Score = IDF × TF / (TF + k1 × (1 - b + b × docLength / avgDocLength))

---

### Step C.6: Complete HybridSearchService

**What to do:** Implement RRF fusion and permission-aware search.

**How (step by step):**
1. `search(String query, String userRole, int k)`:
   a. Build permission filter from `userRole` (which roles can see what)
   b. Call `vectorStore.search()` with filter → get top 20 semantic results with ranks
   c. Call `bm25.search()` with filter → get top 20 keyword results with ranks
   d. Apply RRF: for each unique chunk, compute `1/(k+rank_semantic) + 1/(k+rank_keyword)`
   e. Sort by RRF score descending
   f. Return top K=5

**Core Java concepts used:** `Map<String, Integer>` (chunk_id → rank), `List`, sorting, `double` arithmetic

**Why:** RRF combines semantic and keyword search without needing to tune weights. A chunk that ranks high in both searches gets boosted.

**When:** Called on every user question, before the LLM.

**Permission filter logic:**
- Role "employee": see chunks where `allowed_roles` contains "employee" OR `sensitivity = "public"`
- Role "intern": see only `sensitivity = "public"` chunks
- Role "finance": see chunks where `allowed_roles` contains "finance" OR `sensitivity = "public"`
- Default: most restrictive (never public if no rules declared)

---

## D. Stepwise Implementation Guide — Part B: QA Engine, Permissions, Tracing, Evals

### Step D.1: Complete TracingService

**What to do:** Implement trace creation, stage recording, and latency tracking.

**How (step by step):**
1. Generate a unique `traceId` (use `java.util.UUID.randomUUID().toString()`)
2. `startTrace(question, userRole, accessFilters)` — create a new `Trace` with start time
3. `recordStage(trace, stageName, startTime)` — record latency for a stage
4. `finishTrace(trace, answer, citations)` — set final answer, total latency
5. Return the completed `Trace` object

**Core Java concepts used:** `UUID`, `System.currentTimeMillis()`, `Map`, `List`, `record`

**Why:** Every answer must carry a `trace_id` for debugging. If something goes wrong, you can trace exactly what happened.

**When:** Created at the start of each question, finished when the answer is returned.

---

### Step D.2: Complete QaEngineService

**What to do:** Orchestrate the full QA pipeline: search → prompt → LLM → response.

**How (step by step):**
1. `answer(QaRequest request)`:
   a. Start trace with question, userRole, access filters
   b. Call `hybridSearchService.search(question, userRole, 5)` → get top 5 chunks
   c. If no chunks returned → return refusal response ("I don't have enough information")
   d. Build prompt: "Answer using only this context. Cite with [1], [2]. If unsupported, say 'I don't have enough information.'"
   e. Call `chatModel.chat(prompt)` → get LLM response
   f. Parse citations from the LLM response (look for [1], [2] markers)
   g. Determine `grounded`: true if answer cites sources, false if refusal
   h. Finish trace, return `QaResponse`

**Core Java concepts used:** Method chaining, `if-else`, `String`, `List`, `record`, exception handling

**Why:** This is the core of Part B — turning retrieval into trustworthy, cited answers.

**When:** Called on every POST /ask request.

**Refusal rule:** If the retrieved context doesn't support the answer, return "I don't have enough information" with `grounded: false` and empty citations. Never reveal that restricted documents exist.

---

### Step D.3: Complete RagController

**What to do:** Fix the controller to properly handle requests and return JSON.

**How (step by step):**
1. Fix the `ask()` method signature: change `public <QaRequest> String ask(...)` to `public QaResponse ask(@Valid QaRequest request)`
2. Inject `QaEngineService` via constructor
3. Call `qaEngine.answer(request)` and return the result
4. Add `@Validated` to the class for input validation

**Core Java concepts used:** `@Inject`, `@Controller`, `@Post`, `@Valid`, method return types

**Why:** The controller is the HTTP entry point. It must accept JSON, validate it, call the service, and return JSON.

**When:** Every HTTP request to POST /api/ask.

---

### Step D.4: Build Eval Suite

**What to do:** Create `EvalSuite` and `EvalRunner` to test answer quality.

**How (step by step):**
1. Create 25+ `EvalQuestion` records with: question, userRole, expectedDocId, expectedAnswer, isPermissionTrap, isUnanswerable
2. Include:
   - Answerable questions for different roles (employee, finance, intern, exec)
   - Permission traps (intern asking about Q3 revenue → should refuse)
   - Unanswerable questions (documents don't contain the info)
3. `EvalSuite.runAll()` — for each question, call the QA engine, compute metrics:
   - **Recall@K**: Is the expected document in the top K results?
   - **MRR**: Mean Reciprocal Rank of the expected document
   - **Answer correctness**: Does the answer contain the expected fact?
   - **Citation accuracy**: Are cited documents the expected ones?
   - **Faithfulness**: Is every claim supported by cited text?
   - **Permission leak rate**: Does restricted content appear? (must be 0)
   - **Latency**: p50 and p95 end-to-end and per stage
4. `EvalRunner` — JUnit test that runs EvalSuite and asserts thresholds

**Core Java concepts used:** `List`, `for` loop, `if-else`, `double` math, JUnit assertions

**Why:** The eval suite proves your system works and prevents regressions. CI must fail if metrics drop below thresholds.

**When:** Run on every pull request via GitHub Actions.

---

### Step D.5: Create GitHub Actions CI Workflow

**What to do:** Create `.github/workflows/evals.yml` that runs evals on every PR.

**How (step by step):**
1. Create `.github/workflows/evals.yml`
2. On `pull_request`, run `./gradlew test`
3. If any test fails or metric drops below threshold, the build fails

**Why:** CI ensures quality regressions are caught before they ship.

---

### Step D.6: Create Dataset (30+ Documents)

**What to do:** Create company documents across 4+ departments with access rules.

**How (step by step):**
1. Create `src/main/resources/documents/` folder
2. Add documents for: Finance, HR, Engineering, Legal, IT
3. Include different types: PDF, DOCX, TXT, MD
4. Include different sensitivity levels: Public, Internal, Confidential, Restricted
5. Include access rules: some documents only for finance or executives
6. At least 30 documents total

**Why:** Required for testing, demo, and the assignment submission.

---

### Step D.7: Create Jupyter Notebook Experiments

**What to do:** Document experiments comparing chunking and search strategies.

**How (step by step):**
1. Compare structure-aware chunking vs fixed-size chunking
2. Compare semantic-only, keyword-only, and hybrid search on recall@K
3. Document one failure found in evals and how you fixed it

**Why:** Shows you understand the tradeoffs and can analyze results.

---

## E. Interview Preparation Guide (Friday Morning)

### Core Java Concepts You Will Be Asked

| Topic | What to Say | Example from This Project |
|-------|-------------|---------------------------|
| **What is a Java record?** | Immutable data carrier, auto-generates constructor/getters/equals/hashCode/toString | `QaRequest`, `QaResponse`, `DocumentChunk` |
| **What is dependency injection?** | Framework provides dependencies instead of class creating them | `@Inject` in `HybridSearchService` constructor |
| **What is @Singleton?** | One instance shared across the application | `EmbeddingService`, `QaEngineService` |
| **What is the difference between == and .equals() for strings?** | `==` compares references, `.equals()` compares text content | Never use `==` for string comparison |
| **What is try-with-resources?** | Automatically closes resources like Streams | `try (Stream<Path> paths = Files.walk(folder))` |
| **What is List vs ArrayList?** | List is interface, ArrayList is implementation | `List<DocumentChunk> chunks = new ArrayList<>()` |
| **What is final?** | Cannot be changed; used for immutability | `private final VectorStoreService vectorStore` |
| **What is a Stream?** | Functional-style collection processing | `paths.filter(...).forEach(...)` |

### RAG Concepts You Will Be Asked

| Topic | What to Say |
|-------|-------------|
| **What is RAG?** | Retrieval-Augmented Generation: retrieve relevant documents, then use an LLM to answer based on them |
| **What is hybrid search?** | Combining keyword (BM25) and semantic (vector) search for better results |
| **What is RRF?** | Reciprocal Rank Fusion: combines rankings from multiple searches using rank positions, not raw scores |
| **Why filter permissions before retrieval?** | Prevents restricted text from reaching the LLM; defense in depth |
| **What is a trace_id?** | Unique identifier for each request, enables end-to-end debugging |
| **What is grounding?** | Ensuring every answer claim is supported by cited source text |

### Common Interview Questions and Answers

**Q: "How does permission-aware retrieval work?"**
A: The user's role is converted into a SQL filter that restricts which chunks the vector store and BM25 index can return. Restricted chunks never leave the database, so the LLM never sees them. An intern asking about Q3 revenue gets the same response as if the document didn't exist.

**Q: "What happens if the documents don't contain the answer?"**
A: The QA engine detects that no relevant chunks were retrieved, or the LLM determines the context doesn't support the question. It returns "I don't have enough information" with `grounded: false` and empty citations.

**Q: "Why use Java records instead of classes?"**
A: Records are immutable, concise, and auto-generate boilerplate (constructor, getters, equals, hashCode, toString). They are ideal for data transfer objects like request/response models.

**Q: "What is Micronaut's role in this project?"**
A: Micronaut provides dependency injection (`@Inject`, `@Singleton`), HTTP controller (`@Controller`, `@Post`), JSON serialization (Jackson), and configuration (`@Value`, `application.properties`). It compiles ahead-of-time for fast startup.

**Q: "How does RRF work?"**
A: For each chunk appearing in semantic or BM25 results, compute `1/(k + rank_semantic) + 1/(k + rank_keyword)`. Chunks appearing in both lists get boosted. No weight tuning needed.

### Code Review Checklist (Before Submitting)

- [ ] All services are `@Singleton` with `@Inject` constructors
- [ ] No `new ServiceClass()` anywhere — all dependencies injected
- [ ] Permission filter applied in SQL/query, not after retrieval
- [ ] Refusal returns "I don't have enough information" with `grounded: false`
- [ ] Every response includes `trace_id`
- [ ] All model classes are `record` types
- [ ] Strings compared with `.equals()`, not `==`
- [ ] `try-with-resources` used for Streams and file operations
- [ ] Controller returns `QaResponse`, not `String`
- [ ] Eval suite has 25+ questions including permission traps and unanswerable questions
- [ ] GitHub Actions workflow runs evals on PR

---

## F. Summary: Order of Implementation

1. **Week 1 (Days 1-2):** Complete `DocumentLoaderService` (PDF/DOCX support), `ChunkingService` (structure-aware)
2. **Week 1 (Days 3-4):** Complete `EmbeddingService`, `VectorStoreService` (pgvector)
3. **Week 1 (Day 5):** Complete `BM25Service`, `HybridSearchService` (RRF + permission filter)
4. **Week 2 (Days 1-2):** Complete `TracingService`, `QaEngineService`, fix `RagController`
5. **Week 2 (Days 3-4):** Build `EvalSuite`, 25+ eval questions, GitHub Actions CI
6. **Week 2 (Day 5):** Create dataset (30+ documents), Jupyter notebook, interview prep

**Total estimated time: 10-12 days of focused work**

Good luck with your Friday interview! The key is to understand *why* each design decision was made, not just *how* to code it.
