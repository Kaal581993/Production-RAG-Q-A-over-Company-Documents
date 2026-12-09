# Code Implementation & Explanation Guide

> **Note:** This document breaks down every section from `project-implementation-plan.md` into step-by-step, line-by-line, and concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Table of Contents

1. [Step C.2: Complete `ChunkingService` (Structure-Aware)](#step-c2-complete-chunkingservice-structure-aware)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `ChunkingService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-chunkingservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented)
   - [5. Step-by-Step Guide for Remaining Work in `ChunkingService`](#5-step-by-step-guide-for-remaining-work-in-chunkingservice)
   - [6. Verification Checklist Before Moving to Step C.3](#6-verification-checklist-before-moving-to-step-c3)
2. [Step C.3: Complete `EmbeddingService` (Text → Vector)](#step-c3-complete-embeddingservice-text-to-vector)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c3)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c3)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `EmbeddingService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-embeddingservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c3)
   - [5. Step-by-Step Guide for Remaining Work in `EmbeddingService`](#5-step-by-step-guide-for-remaining-work-in-embeddingservice)
   - [6. Verification Checklist Before Moving to Step C.4](#6-verification-checklist-before-moving-to-step-c4)
3. [Step C.4: Complete `VectorStoreService` (pgvector Storage + Similarity Search)](#step-c4-complete-vectorstoreservice-pgvector-storage-similarity-search)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c4)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c4)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `VectorStoreService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-vectorstoreservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c4)
   - [5. Step-by-Step Guide for Remaining Work in `VectorStoreService`](#5-step-by-step-guide-for-remaining-work-in-vectorstoreservice)
   - [6. Verification Checklist Before Moving to Step C.5](#6-verification-checklist-before-moving-to-step-c5)
4. [Step C.5: Complete `Bm25Service` (Keyword Search Index)](#step-c5-complete-bm25service-keyword-search-index)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c5)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c5)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `BM25Service.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-bm25servicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c5)
   - [5. Step-by-Step Guide for Remaining Work in `Bm25Service`](#5-step-by-step-guide-for-remaining-work-in-bm25service)
   - [6. Verification Checklist Before Moving to Step C.6](#6-verification-checklist-before-moving-to-step-c6)
5. [Step C.6: Complete `HybridSearchService` (RRF Fusion + Permission Filter)](#step-c6-complete-hybridsearchservice-rrf-fusion-permission-filter)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c6)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c6)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `HybridSearchService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-hybridsearchservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c6)
   - [5. Step-by-Step Guide for Remaining Work in `HybridSearchService`](#5-step-by-step-guide-for-remaining-work-in-hybridsearchservice)
   - [6. Verification Checklist Before Moving to Step C.7](#6-verification-checklist-before-moving-to-step-c7)
6. [Step C.7: Complete `QaEngineService` (Orchestrate Search → LLM → Response)](#step-c7-complete-qaengineservice-orchestrate-search-llm-response)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c7)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c7)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `QaEngineService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-qaengineservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c7)
   - [5. Step-by-Step Guide for Remaining Work in `QaEngineService`](#5-step-by-step-guide-for-remaining-work-in-qaengineservice)
   - [6. Verification Checklist Before Moving to Step C.8](#6-verification-checklist-before-moving-to-step-c8)
7. [Step C.8: Complete `TracingService` (trace_id, Latency, Stage Recording)](#step-c8-complete-tracingservice-trace-id-latency-stage-recording)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c8)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c8)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `TracingService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-tracingservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c8)
   - [5. Step-by-Step Guide for Remaining Work in `TracingService`](#5-step-by-step-guide-for-remaining-work-in-tracingservice)
   - [6. Verification Checklist Before Moving to Step C.9](#6-verification-checklist-before-moving-to-step-c9)
8. [Step C.9: Complete `RagController` (HTTP Endpoint)](#step-c9-complete-ragcontroller-http-endpoint)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c9)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c9)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `RagController.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-ragcontrollerjava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c9)
   - [5. Step-by-Step Guide for Remaining Work in `RagController`](#5-step-by-step-guide-for-remaining-work-in-ragcontroller)
   - [6. Verification Checklist Before Moving to Step C.10](#6-verification-checklist-before-moving-to-step-c10)
9. [Step C.10: Complete `DocumentLoaderService` (PDF/DOCX/TXT Loading)](#step-c10-complete-documentloaderservice-pdf-docx-txt-loading)
   - [1. Big Picture: What, Why, When, and Data Flow](#1-big-picture-what-why-when-and-data-flow-step-c10)
   - [2. Word-by-Word Breakdown of the Core Java Concepts Used](#2-word-by-word-breakdown-of-the-core-java-concepts-used-step-c10)
   - [3. Step-by-Step Walkthrough of What Is Currently Done in `DocumentLoaderService.java`](#3-step-by-step-walkthrough-of-what-is-currently-done-in-documentloaderservicejava)
   - [4. Status Audit: What Is Implemented vs. What Is To Be Implemented](#4-status-audit-what-is-implemented-vs-what-is-to-be-implemented-step-c10)
   - [5. Step-by-Step Guide for Remaining Work in `DocumentLoaderService`](#5-step-by-step-guide-for-remaining-work-in-documentloaderservice)
   - [6. Verification Checklist Before Moving to Part B](#6-verification-checklist-before-moving-to-part-b)

---

## Step C.2: Complete `ChunkingService` (Structure-Aware)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Takes one loaded document (`RawDocument`) plus its access/metadata fields and splits it into a `List<DocumentChunk>` along natural structural boundaries (headings, sections, paragraphs, and tables).
- **Why structure-aware instead of fixed-size:** Fixed-size chunking (e.g., every 500 characters) cuts sentences in half, separates a heading from its body, and splits tables across chunks. Structure-aware chunking keeps complete thoughts and sections together, improving both semantic search and BM25 keyword search.
- **When it runs:** During the **Ingestion Pipeline**, right after `DocumentLoaderService` loads files into `RawDocument` objects and right before `EmbeddingService` converts each chunk's text into a vector.
- **Target chunk size:** Aim for **300–500 words per chunk**. Too small loses surrounding context; too large dilutes the meaning of the vector embedding.

```
RawDocument (full text + title + fileType)
   + metadata (docId, department, sensitivity, allowedRoles, lastUpdated [Timestamp])
        │
        ▼  [ChunkingService.chunk(...)]
List<DocumentChunk> (each with chunkId = docId:chunkIndex, headingPath, chunkText, embedding = null)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `ChunkingService` |
|---|---|---|
| `@Singleton` | Micronaut annotation telling the framework to create **one** shared instance of `ChunkingService` at startup. | Allows other services to inject `ChunkingService` via `@Inject` instead of using `new ChunkingService()`. |
| `RawDocument doc` | A Java `record` (immutable data carrier) with auto-generated accessor methods like `doc.content()` and `doc.title()`. | Supplies the raw text (`doc.content()`) and document title (`doc.title()`) to be chunked. |
| `Timestamp lastUpdated` | `java.sql.Timestamp` representing a date/time value matching PostgreSQL/JDBC timestamp columns. | Stored directly in `DocumentChunk.lastUpdated()` so every chunk knows when its source document was updated. |
| `String.split(...)` | Method on `String` that breaks one long string into a `String[]` array wherever a separator pattern matches. | Splits `doc.content()` into individual lines so you can inspect the document one line at a time. *(Tip: splitting on `"\\R"` handles both `\n` and Windows `\r\n` line endings cleanly; `"\n"` only splits on LF.)* |
| `List<String>` + `new ArrayList<>()` | `List` is the ordered-collection interface; `ArrayList` is the resizable array implementation. | Used twice: once for `chunks` (`List<DocumentChunk>`) to collect output, and once for `headingStack` (`List<String>`) to track nested headings. |
| `StringBuilder` | A **mutable** text buffer. Unlike `String` (which creates a brand-new object in memory on every `+`), `StringBuilder` edits the same buffer in place. | Accumulates non-heading body lines via `.append(line).append("\n")`, checks if text exists, converts to `String` via `.toString()`, and resets for the next chunk via `.setLength(0)`. |
| `String.join(" > ", headingStack)` | Static method on `String` that concatenates every item in a list with `" > "` placed *between* items (and nowhere at the ends). | Turns a stack like `["Travel Policy", "Meals", "Domestic"]` into the breadcrumb `"Travel Policy > Meals > Domestic"`. |
| `for (String line : lines)` | Enhanced for-loop ("for-each"). Reads each element of `lines` sequentially into the temporary variable `line`. | Drives the line-by-line parser from top to bottom of the document. |
| `if-else` | Conditional branching statement. | Decides whether the current line starts a new heading (save old chunk, update heading stack) or belongs to the body of the current section (append to `StringBuilder`). |
| `record` (`DocumentChunk`) | Immutable data carrier holding 10 fixed fields in exact positional order. | Every finished section is packaged into `new DocumentChunk(...)` and added to the output list. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `ChunkingService.java`

This walks line-by-line through what is **currently written** in `src/main/java/com/llm/app/service/ChunkingService.java` (lines 1–55):

#### Step 1: Class Registration & Method Signature (Lines 11–16)
- `@Singleton` registers `ChunkingService` as a Micronaut-managed singleton bean.
- `chunk(RawDocument doc, String docId, String department, String sensitivity, List<String> allowedRoles, Timestamp lastUpdated)` accepts the document and all its metadata (with `lastUpdated` typed as `java.sql.Timestamp`, matching `DocumentChunk.java`) and returns `List<DocumentChunk>`.

#### Step 2: State Initialization (Lines 17–22)
- `chunks` (`new ArrayList<>()`): Collects every `DocumentChunk` built for this document.
- `lines` (`doc.content().split("\n")`): Breaks the full document text into an array of individual lines.
- `headingStack` (`new ArrayList<>()`): Acts as a stack where index `0` is H1 (`#`), index `1` is H2 (`##`), index `2` is H3 (`###`), etc.
- `currentChunk` (`new StringBuilder()`): Accumulates body lines belonging to the active section.
- `currentHeadingPath` (`""`): Holds the `" > "` breadcrumb for the section currently being accumulated.
- `chunkIndex` (`0`): Sequential counter used to give every chunk a unique `chunkId` (`docId + ":" + chunkIndex`).

#### Step 3: Line-by-Line Loop & Heading Detection (Lines 24–25)
- `for (String line : lines)` scans the document from top to bottom.
- `if (line.startsWith("#"))` checks whether the current line begins a Markdown heading.

#### Step 4: Flushing the Previous Section on a New Heading (Lines 27–31)
- When a heading line is encountered, **before** changing `currentHeadingPath`, the code checks `if (currentChunk.length() > 0)`.
- If there is accumulated text from the previous section, it calls `createChunk(...)`, passes `chunkIndex++` (post-increment: uses current value, then adds 1), appends the `DocumentChunk` to `chunks`, and resets the buffer with `currentChunk.setLength(0)`.

#### Step 5: Updating the Heading Stack & Breadcrumb Path (Lines 32–39)
- Computes `int level = line.indexOf(' ');` (expects `# ` = 1, `## ` = 2, `### ` = 3).
- Extracts `headingText = line.substring(level + 1).trim();`.
- Pops deeper or equal headings: `while (headingStack.size() >= level)` removes the last item (`headingStack.remove(headingStack.size() - 1)`).
  - *Example:* Stack is `["Travel Policy", "Meals", "Alcohol"]` (size 3). You see `## Lodging` (level 2). It pops `"Alcohol"` (size 2) and `"Meals"` (size 1), stopping when size `< 2`.
- Pushes `headingText` onto `headingStack` -> `["Travel Policy", "Lodging"]`.
- Joins with `String.join(" > ", headingStack)` -> `currentHeadingPath = "Travel Policy > Lodging"`.

#### Step 6: Accumulating Non-Heading Lines (Lines 40–42)
- In the `else` branch, every non-heading line is appended to `currentChunk` followed by `"\n"`.

#### Step 7: Flushing the Final Section & Returning (Lines 44–48)
- After the `for` loop ends, no subsequent heading will trigger a save, so lines 45–47 check `if (currentChunk.length() > 0)` one last time, call `createChunk(...)`, and add the final chunk to `chunks`.
- Returns `chunks`.

#### Step 8: Building `DocumentChunk` in `createChunk(...)` (Lines 51–54)
- Builds `String chunkId = docId + ":" + chunkIndex;` (e.g., `"hr_travel_policy:0"`).
- Calls `new DocumentChunk(chunkId, docId, title, department, sensitivity, allowedRoles, lastUpdated, currentHeadingPath, chunkText, null)` passing all 10 fields required by the `DocumentChunk` record, leaving `embedding` as `null` for Step C.3 (`EmbeddingService`).

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `ChunkingService.java`
- [x] Micronaut `@Singleton` service declaration (`ChunkingService`)
- [x] `chunk(...)` method signature accepting `RawDocument` + metadata (`docId`, `department`, `sensitivity`, `allowedRoles`, `Timestamp lastUpdated`)
- [x] `chunkIndex` sequential counter generating `docId:chunkIndex` IDs
- [x] Line-by-line parsing loop over `doc.content()`
- [x] Basic `#` heading detection (`line.startsWith("#")`)
- [x] `headingStack` push/pop logic and `String.join(" > ", headingStack)` breadcrumb creation
- [x] Flushing previous chunk before updating `currentHeadingPath` and resetting `StringBuilder`
- [x] Flushing the final trailing chunk after the loop
- [x] `createChunk(...)` helper populating all 10 fields of `DocumentChunk` (with `embedding = null`)

#### B. List of Things Still To Be Implemented (and Bugs to Fix) in `ChunkingService.java`

1. **Bug Fix — Unsafe heading level parsing (`indexOf(' ')` crash risk on lines 25, 33–37):**
   - If a line is `#NoSpace`, `###` with nothing after it, or `####` with trailing spaces only, `line.indexOf(' ')` returns `-1` (or the wrong index).
   - When `level == -1`, `while (headingStack.size() >= -1)` is **always true** and throws `IndexOutOfBoundsException` when removing from an empty `headingStack`.
   - Also, `"  ## Subheading"` (leading whitespace) is missed by `line.startsWith("#")`, and more than 6 `#` characters are not real headings.

2. **Bug Fix — Null / blank input guard (line 18):**
   - If `doc == null` or `doc.content() == null` or `doc.content().isBlank()`, `doc.content().split("\n")` throws a `NullPointerException` or creates junk output.

3. **Bug Fix — Windows CRLF line endings (line 18):**
   - `split("\n")` leaves `\r` at the end of lines from Windows-formatted files, which can interfere with string matching and whitespace checks.

4. **Bug Fix — Whitespace-only chunks (lines 27, 45, 53):**
   - `currentChunk.length() > 0` is `true` for buffers containing only blank lines (`"\n\n"`), creating empty chunks. `chunkText` is also not `.trim()`med.

5. **Missing Feature — Fenced code block protection (```` ``` ```` / `~~~`):**
   - Comments like `# set timeout` inside a Markdown code block start with `#` and will currently be misclassified as document headings, corrupting `headingStack` and splitting the code block.

6. **Missing Feature — Keeping Markdown tables intact:**
   - Markdown table rows (lines starting with `|` after trimming) must never be split mid-table when size-based splitting runs.

7. **Missing Feature — Enforcing the 300–500 word target chunk size:**
   - **Oversized sections:** A 1,500-word section with no subheadings currently becomes a single giant chunk, diluting embedding semantics and risking token limits.
   - **Tiny / heading-only sections:** A heading immediately followed by a subheading, or a 1-line intro, may produce overly tiny chunks; also, `chunkText` currently omits the heading text itself (only storing it in `headingPath`), which can hurt BM25 keyword matching on heading terms.

8. **Missing Feature — PDF / DOCX / plain-text heading support:**
   - Currently `ChunkingService` only detects `#` Markdown headings. PDF/DOCX/TXT documents extracted as plain text have no `#` prefixes unless either `DocumentLoaderService` converts PDF/DOCX structure into `#` headings (recommended) or `ChunkingService` adds fallback heading detection (numbered headers like `1.2 Section`, ALL-CAPS headers, etc.).

9. **Missing Feature — Fail-secure metadata defaults:**
   - If `sensitivity` is `null`/blank, default to `"Restricted"` (never `"Public"`). If `allowedRoles` is `null`, normalize to `List.of()` (empty immutable list) rather than letting `null` propagate into retrieval filters.

10. **Missing Feature — Unit Tests (`ChunkingServiceTest.java`):**
    - No automated JUnit tests yet verifying normal headings, skipped heading levels (`#` -> `###`), `#NoSpace`, code blocks, tables, >500-word sections, and `docId:index` numbering.

---

### 5. Step-by-Step Guide for Remaining Work in `ChunkingService`

Follow these steps in order (without changing `DocumentChunk` or breaking the existing `chunk(...)` signature):

1. **Add defensive guards at the top of `chunk(...)`:**
   - Return `List.of()` immediately if `doc == null || doc.content() == null || doc.content().isBlank()`.
   - Normalize `sensitivity`: if `null` or blank, set to `"Restricted"`.
   - Normalize `allowedRoles`: if `null`, use `List.of()`; otherwise `List.copyOf(allowedRoles)` so the chunk stays truly immutable.
   - Split lines with `doc.content().split("\\R")` to support both `\n` and `\r\n`.

2. **Track code blocks while looping:**
   - Declare `boolean inCodeBlock = false;` before the `for` loop.
   - Inside the loop, check `String trimmed = line.stripLeading();`.
   - If `trimmed.startsWith("```") || trimmed.startsWith("~~~")`, flip `inCodeBlock = !inCodeBlock;`, append the line to `currentChunk`, and `continue` to the next line.

3. **Replace `line.startsWith("#")` + `indexOf(' ')` with a safe heading parser helper:**
   - Create a private helper (e.g., `parseHeadingLevel(String trimmedLine)`) that only runs when `!inCodeBlock`:
     - Count consecutive `'#'` characters from index `0` up to 6.
     - Require `level >= 1 && level <= 6`.
     - Require a space or tab immediately after the `#` characters (`trimmedLine.length() > level && Character.isWhitespace(trimmedLine.charAt(level))`).
     - Extract `headingText = trimmedLine.substring(level).trim();` and require `!headingText.isEmpty()`.
     - If any check fails (e.g., `#hashtag`, `#######`, `#`), treat it as a normal body line—not a heading.
   - In the stack pop loop, keep `while (headingStack.size() >= level && !headingStack.isEmpty())` so it can never crash.

4. **Fix blank-chunk flushing & include heading context in `chunkText`:**
   - Replace `currentChunk.length() > 0` with `!currentChunk.toString().isBlank()` in both the heading flush and the post-loop final flush.
   - Pass `currentChunk.toString().trim()` into `createChunk(...)`.
   - *(Recommended for retrieval quality)*: Prepend `currentHeadingPath` (or the heading line itself) at the start of `currentChunk` right after updating `currentHeadingPath`, or inside `createChunk`, so BM25 keyword search also matches words in the section title.

5. **Protect tables & split oversized sections (300–500 words):**
   - Write a small helper `countWords(String text)` (e.g., counting whitespace-separated tokens).
   - Detect table lines via `boolean isTableLine = trimmed.startsWith("|");`.
   - On non-heading lines, after appending `line`:
     - Only consider splitting when **all** of these are true:
       1. `!inCodeBlock` (never cut a code block in half)
       2. `!isTableLine` and the current line is blank (`trimmed.isEmpty()` — i.e., a natural paragraph boundary after any table has ended)
       3. `countWords(currentChunk.toString()) >= 350` (within the 300–500 word target window)
     - When those conditions hold, flush `currentChunk` using the **same** `currentHeadingPath`, increment `chunkIndex`, and clear `currentChunk`.
     - *(Safety cap)*: If a single unbroken block (other than a table) somehow grows past a hard ceiling like 550–600 words with no blank lines, split at the last sentence boundary (`. `) or line break.

6. **Handle non-Markdown documents (PDF / DOCX / TXT):**
   - **Preferred approach (when completing Step C.1 `DocumentLoaderService`):** Convert DOCX heading styles (`Heading 1`, `Heading 2`) and PDF large/bold section headers into `# ` / `## ` Markdown lines during extraction so `ChunkingService` handles all 4 file types uniformly.
   - **Fallback in `ChunkingService`:** If `doc.fileType()` is `"txt"` or `"pdf"` and no `#` headings exist, optionally detect numbered headings (e.g., regex `^(\d+\.)+\s+.+`) or short ALL-CAPS lines as level-1/level-2 headings.

7. **Write JUnit tests (`ChunkingServiceTest`):**
   - Test multi-level Markdown (`#`, `##`, `###`, jumping back to `##` and `#` -> `###`).
   - Test `#NoSpace` and `#` alone (verify no `IndexOutOfBoundsException`).
   - Test `# comment` inside a ```` ``` ```` code block (verify it stays in the body).
   - Test a Markdown table inside a long section (verify all `|` rows stay in one chunk).
   - Test an 800-word section without headings (verify it splits into ~350–500 word chunks sharing the same `headingPath` and sequential `docId:0`, `docId:1` IDs).
   - Test `null` / empty content, `null` `allowedRoles`, and blank `sensitivity` (verify fail-secure `"Restricted"` default).

---

### 6. Verification Checklist Before Moving to Step C.3

- [ ] **No space after `#`:** `#Title` or `###` without a space does not crash `indexOf(' ')` / `headingStack.remove(...)`.
- [ ] **Skipped heading levels:** Jumping from `#` (level 1) directly to `###` (level 3) works cleanly.
- [ ] **Text before the first heading:** Intro paragraphs before any `#` default cleanly (`""` or `doc.title()`) without `null`.
- [ ] **Code blocks containing `#`:** Lines like `# comment` inside ```` ``` ```` are ignored as headings.
- [ ] **Tables:** Consecutive `|` table rows stay together in the same chunk.
- [ ] **Long sections (>500 words):** Split cleanly at paragraph boundaries while keeping the same `headingPath`.
- [ ] **No blank chunks:** Blank-only buffers do not emit chunks; `chunkText` is trimmed.
- [ ] **Deterministic `chunkId`:** Every chunk gets `docId:0`, `docId:1`, `docId:2`, ... with no duplicates.
- [ ] **CRLF line endings:** Splitting handles `\r\n` as well as `\n`.
- [ ] **Fail-secure metadata:** Missing `sensitivity` defaults to `"Restricted"`; `null` `allowedRoles` becomes `List.of()`.

---

# Step C.3: Complete `EmbeddingService` (Text → Vector)

> **Note:** This section breaks down `EmbeddingService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.3: Complete `EmbeddingService` (Text → Vector)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Wraps the LangChain4j `EmbeddingModel` and converts plain text (`String`) into a numerical vector (`double[]`) that pgvector can store and search. It is the single point in the system where human language becomes machine-searchable math.
- **Why a dedicated service:** Embedding is an external I/O call (to Ollama, OpenAI, or Hugging Face). It can fail, be slow, or return unexpected dimensions. Centralizing it in one `@Singleton` service means you control retries, caching, null guards, and dimension validation in exactly one place.
- **When it runs:** During the **Ingestion Pipeline**, right after `ChunkingService` produces `List<DocumentChunk>` (with `embedding = null`) and right before `VectorStoreService` persists each chunk to pgvector. It also runs at query time inside `HybridSearchService` to embed the user's question before semantic search.
- **Target output:** A `double[]` array (typically 384–1536 dimensions depending on the model) where every element is a floating-point value representing the semantic meaning of the input text.

```
DocumentChunk.chunkText (String)
    │
    ▼  [EmbeddingService.embed(text)]
double[] embedding (vector)
    │
    ▼  [VectorStoreService.store(chunk)]
pgvector row (chunk_id, embedding, metadata)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `EmbeddingService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the `EmbeddingModel` client is created once and reused across all chunk embeddings and query embeddings. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects the pre-configured `EmbeddingModel` bean (Ollama or OpenAI) so `EmbeddingService` never calls `new EmbeddingModel()`. |
| `EmbeddingModel` | LangChain4j interface for text→vector conversion. | The underlying provider (Ollama `mxbai-embed-large`, OpenAI `text-embedding-3-small`, etc.) that does the actual embedding work. |
| `embed(String text)` | Method on `EmbeddingModel` that takes one string and returns an `Embedding` object. | Called once per chunk's `chunkText` and once per user question at query time. |
| `Embedding` | LangChain4j value object wrapping a vector. | Returned by `embed()`; you call `.content()` or `.vectorAsDoubleArray()` to extract the raw `double[]`. |
| `double[]` | Java primitive array of 64-bit floating-point numbers. | The final vector representation stored in pgvector and compared via cosine similarity or L2 distance. |
| `String.isBlank()` | Returns `true` if the string is empty or contains only whitespace. | Guard clause: embedding blank text wastes an API call and returns a meaningless vector. |
| `try-catch` | Exception handling block. | Wraps the external API call so a network failure or model error doesn't crash the ingestion pipeline. |
| `@Value("${key:default}")` | Micronaut annotation reading from `application.properties`. | Injects configuration like the embedding model name, batch size, or retry count without hardcoding. |
| `List<DocumentChunk>` | Ordered list of chunk records. | Input/output shape for batch embedding: embed every chunk in a document and attach the vector to each. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `EmbeddingService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/EmbeddingService.java` (lines 1–21):

#### Step 1: Package & Imports (Lines 1–6)
- `package com.llm.app.service;` — Places the class in the service layer.
- `import dev.langchain4j.data.embedding.Embedding;` — The LangChain4j value object holding the vector result.
- `import dev.langchain4j.model.embedding.EmbeddingModel;` — The LangChain4j interface for text→vector conversion.
- `import jakarta.inject.Inject;` — Micronaut DI annotation for constructor injection.
- `import jakarta.inject.Singleton;` — Micronaut scope annotation for a single shared instance.

#### Step 2: Class Declaration & Field (Lines 8–11)
- `@Singleton` registers `EmbeddingService` as a Micronaut-managed bean with exactly one instance.
- `private final EmbeddingModel embeddingModel;` — Holds the injected embedding provider. `final` means it cannot be reassigned after construction (immutable reference).

#### Step 3: Constructor with `@Inject` (Lines 13–16)
- `@Inject` on the constructor tells Micronaut: "When you create `EmbeddingService`, automatically resolve and pass the `EmbeddingModel` bean."
- `this.embeddingModel = embeddingModel;` stores the injected provider for use in `embed()`.

#### Step 4: The `embed(String text)` Method (Lines 18–21)
- `public double[] embed(String text)` accepts a text string and returns a `double[]` vector.
- `Embedding embedding = embeddingModel.embed(text).content();` calls the LangChain4j model and extracts the `Embedding` object.
- `return embedding.vectorAsDoubleArray();` converts the embedding to a raw `double[]` for storage in pgvector.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `EmbeddingService.java`
- [x] Micronaut `@Singleton` service declaration (`EmbeddingService`)
- [x] `@Inject` constructor accepting `EmbeddingModel`
- [x] `embed(String text)` method returning `double[]`
- [x] LangChain4j `EmbeddingModel` integration via `.content()` and `.vectorAsDoubleArray()`

#### B. List of Things Still To Be Implemented (and Improvements to Make)

1. **Missing Guard — Null / blank input check:**
   - If `text == null || text.isBlank()`, the call to `embeddingModel.embed(text)` will either throw or return a meaningless vector. Return `null` or an empty `double[0]` early.

2. **Missing Feature — Batch embedding (`embed(List<String>)`):**
   - Embedding chunks one-by-one is slow (one network call per chunk). A batch method that accepts `List<String>` and returns `List<double[]>` reduces API calls and is essential for ingestion of large documents.

3. **Missing Feature — Embedding dimension validation:**
   - Different models produce different vector sizes (e.g., 384 vs 1536). pgvector requires all vectors in a column to have the same dimension. Validate that the returned `double[]` length matches the expected dimension before returning.

4. **Missing Feature — Error handling / retry:**
   - External embedding APIs can fail (network, rate limit, timeout). Wrap the call in `try-catch` and consider a simple retry or fallback so one bad chunk doesn't abort the whole ingestion.

5. **Missing Feature — Configuration via `@Value`:**
   - Model name, batch size, timeout, and expected dimension should be readable from `application.properties` using `@Value("${...:default}")` instead of being hardcoded.

6. **Missing Feature — Caching (optional but recommended):**
   - The same text may be embedded multiple times (e.g., repeated chunks, re-ingestion). A simple `ConcurrentHashMap<String, double[]>` cache avoids redundant API calls.

7. **Missing Feature — Unit Tests (`EmbeddingServiceTest`):**
   - No JUnit tests yet verifying null/blank input, batch embedding, dimension validation, or error handling.

---

### 5. Step-by-Step Guide for Remaining Work in `EmbeddingService`

Follow these steps in order (without changing the `embed(String)` signature or breaking existing callers):

1. **Add defensive null / blank guard at the top of `embed(String text)`:**
   - If `text == null || text.isBlank()`, return `null` (or `new double[0]`) immediately — do not call the external model.

2. **Wrap the external call in `try-catch`:**
   - Catch `Exception` from `embeddingModel.embed(text)`, log the error, and return `null` or rethrow as a domain-specific unchecked exception. Never let a raw LangChain4j exception leak to the caller.

3. **Add a batch method `embedAll(List<String> texts)`:**
   - Accept `List<String> texts`, iterate, call `embed()` on each, collect results into `List<double[]>`.
   - Skip null/blank entries (store `null` in the result list at the same index so callers can align results with inputs).
   - *Advanced:* If the LangChain4j model supports batch embedding natively, use it; otherwise loop.

4. **Add dimension validation:**
   - Define a constant `int EXPECTED_DIMENSION` (read from `@Value` or hardcoded based on your model, e.g., 384 for `mxbai-embed-large`).
   - After getting `double[] vector`, check `vector.length == EXPECTED_DIMENSION`. If not, log a warning and return `null`.

5. **Add `@Value` configuration fields:**
   - `@Value("${rag.embedding.model:mxbai-embed-large}") String modelName;`
   - `@Value("${rag.embedding.dimension:384}") int expectedDimension;`
   - Use these instead of hardcoded values.

6. **Add optional caching:**
   - Declare `private final Map<String, double[]> cache = new ConcurrentHashMap<>();`
   - In `embed()`, check `cache.get(text)` before calling the model; `cache.put(text, vector)` after a successful embedding.

7. **Write JUnit tests (`EmbeddingServiceTest`):**
   - Test `embed(null)` returns `null`/empty without calling the model.
   - Test `embed("")` returns `null`/empty.
   - Test `embed("hello world")` returns a non-null `double[]` of the expected length.
   - Test `embedAll` with a mix of valid, null, and blank strings.
   - Test dimension mismatch returns `null`.
   - (Use a mock `EmbeddingModel` with Mockito so tests don't hit a real API.)

---

### 6. Verification Checklist Before Moving to Step C.4

- [ ] **Null input:** `embed(null)` does not throw; returns `null` or empty array.
- [ ] **Blank input:** `embed("   ")` does not call the external model; returns `null` or empty array.
- [ ] **Valid input:** `embed("sample text")` returns a non-null `double[]` with the expected dimension.
- [ ] **Batch input:** `embedAll(List.of("a", "b", null, ""))` returns a list of the same size with `null` for null/blank entries.
- [ ] **Dimension validation:** A vector of wrong length is rejected (returns `null` or logs a warning).
- [ ] **Error handling:** If the underlying `EmbeddingModel` throws, `EmbeddingService` catches it and does not crash the caller.
- [ ] **`@Singleton` behavior:** Injecting `EmbeddingService` into two different services gives the same instance.
- [ ] **Configuration:** `@Value` fields read from `application.properties` with sensible defaults.

---

# Step C.4: Complete `VectorStoreService` (pgvector Storage + Similarity Search)

> **Note:** This section breaks down `VectorStoreService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.4: Complete `VectorStoreService` (pgvector Storage + Similarity Search)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Wraps pgvector (PostgreSQL with the pgvector extension) to store `DocumentChunk` records with their `double[]` embeddings and perform similarity search. It is the persistence layer for the RAG system's vector index.
- **Why pgvector:** The project plan already includes `micronaut-langchain4j-store-pgvector` in `build.gradle.kts`. pgvector stores embeddings as PostgreSQL columns and supports ANN (approximate nearest neighbor) search using cosine similarity, L2 distance, or inner product — all via standard SQL.
- **When it runs:** During the **Ingestion Pipeline**, right after `EmbeddingService` converts each chunk's text into a `double[]` vector. It also runs at query time inside `HybridSearchService` to find the top-K most similar chunks to the embedded user question.
- **Target output:** `store()` persists chunks; `search()` returns `List<SearchResult>` ranked by semantic similarity, with permission filtering applied so restricted chunks never reach the LLM.

```
DocumentChunk (with embedding = double[])
    │
    ▼  [VectorStoreService.store(chunk)]
pgvector table: document_chunks (chunk_id, doc_id, chunk_text, embedding, metadata)
    │
    ▼  [VectorStoreService.search(queryVector, userRole, topK)]
List<SearchResult> (chunk + semanticScore, filtered by permission)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `VectorStoreService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the pgvector connection / embedding store is created once and reused across all store and search operations. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects the LangChain4j `EmbeddingStore` (pgvector-backed) or a `JdbcTemplate` / `DataSource` so `VectorStoreService` never creates connections manually. |
| `EmbeddingStore<TextSegment>` | LangChain4j interface for storing and searching embeddings. | The pgvector-backed store that provides `add()` and `findNearest()` methods for vector operations. |
| `TextSegment` | LangChain4j wrapper around a `String` with metadata. | Wraps `chunkText` plus `Metadata` (docId, department, sensitivity, allowedRoles, etc.) before storing in pgvector. |
| `Metadata` | LangChain4j key-value map for storing filterable attributes. | Holds chunk metadata (docId, department, sensitivity, allowedRoles, headingPath, lastUpdated) so pgvector can filter by permission at query time. |
| `Embedding` | LangChain4j value object wrapping a `double[]` vector. | Created from the `double[]` produced by `EmbeddingService` and paired with a `TextSegment` for storage. |
| `double[]` | Java primitive array of 64-bit floating-point numbers. | The vector column in pgvector; compared against query vectors using cosine distance (`<->`) or L2 distance (`<->`). |
| `List<SearchResult>` | Ordered list of `SearchResult` records (chunk + scores). | Returned by `search()`; each entry contains the matched `DocumentChunk` and its semantic similarity score. |
| `Permission filter` | SQL `WHERE` clause applied before vector search. | Ensures only chunks the user's role is allowed to see are returned — `allowed_roles` contains user role OR `sensitivity = 'public'`. |
| `Cosine similarity` | Vector distance metric measuring angle between two vectors. | pgvector's `<->` operator returns cosine distance; lower = more similar. Convert to score: `1 - distance`. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `VectorStoreService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/VectorStoreService.java` (lines 1–3):

#### Step 1: Package Declaration (Line 1)
- `package com.llm.app.service;` — Places the class in the service layer.

#### Step 2: Class Declaration (Lines 2–3)
- `public class VectorStoreService { }` — An empty class placeholder. No `@Singleton`, no `@Inject`, no fields, no methods. This is a skeleton that needs full implementation.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `VectorStoreService.java`
- [ ] None — the class is an empty placeholder (`public class VectorStoreService { }`)

#### B. List of Things To Be Implemented in `VectorStoreService.java`

1. **Missing — `@Singleton` annotation:**
   - Add `@Singleton` so Micronaut creates one shared instance and manages its lifecycle.

2. **Missing — `@Inject` constructor with `EmbeddingStore`:**
   - Inject the LangChain4j `EmbeddingStore<TextSegment>` (pgvector-backed) via constructor injection.
   - Alternatively, inject a `DataSource` or `JdbcTemplate` if using raw JDBC/pgvector SQL.

3. **Missing — `store(List<DocumentChunk>)` method:**
   - Accept a list of `DocumentChunk` objects (each with `embedding` already populated by `EmbeddingService`).
   - Convert each `DocumentChunk` to a LangChain4j `TextSegment` with `Metadata` containing all filterable fields (docId, department, sensitivity, allowedRoles, headingPath, lastUpdated).
   - Create `Embedding` objects from the `double[]` vectors.
   - Call `embeddingStore.add(embedding, textSegment)` for each chunk.

4. **Missing — `search(double[] queryVector, String userRole, int topK)` method:**
   - Accept the embedded query vector, the user's role, and the number of results to return.
   - Build a permission filter: `allowed_roles` contains `userRole` OR `sensitivity = 'public'`.
   - Call `embeddingStore.findNearest(queryEmbedding, topK, filter)` to get the top-K most similar permitted chunks.
   - Convert results to `List<SearchResult>` with semantic scores.

5. **Missing — Permission filter construction:**
   - Build a `MetadataFilter` or equivalent that restricts search to chunks where `allowed_roles @> ARRAY[userRole]` OR `sensitivity = 'public'`.
   - This filter must be applied **inside** the vector search query, not after results are returned.

6. **Missing — Configuration via `@Value`:**
   - Table name, distance metric (cosine/L2), default top-K, and index type (HNSW/IVFFlat) should be readable from `application.properties`.

7. **Missing — Error handling:**
   - Wrap pgvector operations in `try-catch` so connection failures don't crash the ingestion or query pipeline.

8. **Missing — Unit Tests (`VectorStoreServiceTest`):**
   - No JUnit tests yet verifying store, search, permission filtering, or error handling.

---

### 5. Step-by-Step Guide for Remaining Work in `VectorStoreService`

Follow these steps in order (without changing `DocumentChunk` or `SearchResult` record structures):

1. **Add `@Singleton` and imports:**
   - Annotate the class with `@Singleton`.
   - Add imports for `jakarta.inject.Inject`, `jakarta.inject.Singleton`, `dev.langchain4j.data.document.Metadata`, `dev.langchain4j.data.document.TextSegment`, `dev.langchain4j.data.embedding.Embedding`, `dev.langchain4j.model.embedding.EmbeddingStore`, `com.llm.app.model.DocumentChunk`, `com.llm.app.model.SearchResult`, `java.util.List`, `java.util.ArrayList`.

2. **Add `@Inject` constructor with `EmbeddingStore<TextSegment>`:**
   - `private final EmbeddingStore<TextSegment> embeddingStore;`
   - `@Inject public VectorStoreService(EmbeddingStore<TextSegment> embeddingStore) { this.embeddingStore = embeddingStore; }`

3. **Implement `store(List<DocumentChunk> chunks)`:**
   - Iterate over each `DocumentChunk`.
   - Create `Metadata metadata = new Metadata();` and put all fields: `docId`, `department`, `sensitivity`, `allowedRoles` (as comma-separated string or JSON), `headingPath`, `lastUpdated`.
   - Create `TextSegment textSegment = TextSegment.from(chunk.chunkText(), metadata);`
   - Create `Embedding embedding = Embedding.from(chunk.embedding());`
   - Call `embeddingStore.add(embedding, textSegment);`

4. **Implement `search(double[] queryVector, String userRole, int topK)`:**
   - Create `Embedding queryEmbedding = Embedding.from(queryVector);`
   - Build a `MetadataFilter` for permission: `allowed_roles` contains `userRole` OR `sensitivity = 'public'`.
   - Call `embeddingStore.findNearest(queryEmbedding, topK, filter);`
   - Convert each result to `SearchResult(chunk, semanticScore, 0.0, 0.0)` (keyword and fused scores are 0.0 here; HybridSearchService fills them).
   - Return `List<SearchResult>`.

5. **Build the permission filter:**
   - Use LangChain4j's `MetadataFilter` or equivalent to express: `allowed_roles` contains user role OR `sensitivity = 'public'`.
   - If using raw SQL via `JdbcTemplate`, the WHERE clause would be: `WHERE allowed_roles @> ARRAY[?::varchar] OR sensitivity = 'public'`.

6. **Add `@Value` configuration:**
   - `@Value("${rag.vectorstore.table:document_chunks}") String tableName;`
   - `@Value("${rag.vectorstore.distance:cosine}") String distanceMetric;`
   - `@Value("${rag.top-k:5}") int defaultTopK;`

7. **Add error handling:**
   - Wrap `embeddingStore.add()` and `embeddingStore.findNearest()` in `try-catch`.
   - Log errors and return empty list or rethrow as domain exception.

8. **Write JUnit tests (`VectorStoreServiceTest`):**
   - Test `store()` persists chunks with correct metadata.
   - Test `search()` returns results sorted by similarity.
   - Test permission filter excludes chunks the user's role cannot see.
   - Test that `sensitivity = 'public'` chunks are visible to all roles.
   - (Use a mock `EmbeddingStore` with Mockito so tests don't hit a real database.)

---

### 6. Verification Checklist Before Moving to Step C.5

- [ ] **`@Singleton` behavior:** Injecting `VectorStoreService` into two different services gives the same instance.
- [ ] **Store persists metadata:** Stored chunks have all filterable fields (docId, department, sensitivity, allowedRoles, headingPath, lastUpdated) in pgvector metadata.
- [ ] **Search returns top-K:** `search()` returns at most `topK` results, ordered by semantic similarity.
- [ ] **Permission filter works:** Chunks with `allowed_roles` not containing the user's role AND `sensitivity != 'public'` are excluded from search results.
- [ ] **Public chunks visible to all:** Chunks with `sensitivity = 'public'` appear in search results for any user role.
- [ ] **SearchResult scores:** Each result has a non-null `DocumentChunk` and a semantic score between 0 and 1.
- [ ] **Error handling:** If pgvector is unavailable, `VectorStoreService` catches the exception and does not crash the caller.
- [ ] **Configuration:** `@Value` fields read from `application.properties` with sensible defaults.

---

# Step C.5: Complete `Bm25Service` (Keyword Search Index)

> **Note:** This section breaks down `Bm25Service` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.5: Complete `Bm25Service` (Keyword Search Index)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Builds and queries a BM25 (Best Match 25) keyword index over document chunks. BM25 is a bag-of-words ranking function that scores chunks based on term frequency and inverse document frequency — complementary to semantic search which captures meaning.
- **Why BM25 alongside semantic search:** Semantic search finds conceptually similar chunks but can miss exact keyword matches (e.g., acronyms, product names, policy numbers). BM25 excels at exact term matching. Hybrid search combines both via Reciprocal Rank Fusion (RRF).
- **When it runs:** During the **Ingestion Pipeline**, right after `VectorStoreService` stores chunks, `Bm25Service` indexes the same chunks for keyword search. At query time, `HybridSearchService` calls `Bm25Service.search()` alongside `VectorStoreService.search()` and fuses the results.
- **Target output:** `index()` stores chunks in the BM25 index; `search()` returns `List<SearchResult>` ranked by BM25 score, with permission filtering applied.

```
DocumentChunk (chunkText + metadata)
    │
    ▼  [Bm25Service.index(chunk)]
BM25 inverted index (term → chunk_id → frequency)
    │
    ▼  [Bm25Service.search(query, userRole, topK)]
List<SearchResult> (chunk + keywordScore, filtered by permission)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `Bm25Service` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the BM25 index is created once and reused across all indexing and search operations. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects configuration or a Lucene `IndexWriter`/`IndexSearcher` if using Apache Lucene for BM25. |
| `Apache Lucene` | Java library for full-text search. | Provides `IndexWriter`, `IndexSearcher`, `BM25Similarity`, `QueryParser` for building and querying the BM25 index. |
| `IndexWriter` | Lucene class for adding documents to an index. | Called during ingestion to add each `DocumentChunk` as a Lucene `Document` with fields for text and metadata. |
| `IndexSearcher` | Lucene class for searching an index. | Called at query time to run a BM25 query and return top-K matching documents. |
| `BM25Similarity` | Lucene's implementation of the BM25 ranking algorithm. | Scores documents based on term frequency, inverse document frequency, and document length normalization. |
| `Document` | Lucene's document representation (fields + values). | Wraps `chunkText` as a searchable field and metadata as stored/filterable fields. |
| `List<SearchResult>` | Ordered list of `SearchResult` records (chunk + scores). | Returned by `search()`; each entry contains the matched `DocumentChunk` and its BM25 keyword score. |
| `Permission filter` | Lucene `Query` wrapper applied alongside BM25 query. | Ensures only chunks the user's role is allowed to see are returned — combined with BM25 query via `BooleanQuery`. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `BM25Service.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/BM25Service.java` (lines 1–3):

#### Step 1: Package Declaration (Line 1)
- `package com.llm.app.service;` — Places the class in the service layer.

#### Step 2: Class Declaration (Lines 2–3)
- `public class BM25Service { }` — An empty class placeholder. No `@Singleton`, no `@Inject`, no fields, no methods. This is a skeleton that needs full implementation.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `BM25Service.java`
- [ ] None — the class is an empty placeholder (`public class BM25Service { }`)

#### B. List of Things To Be Implemented in `Bm25Service.java`

1. **Missing — `@Singleton` annotation:**
   - Add `@Singleton` so Micronaut creates one shared instance and manages its lifecycle.

2. **Missing — Lucene index setup:**
   - Add Apache Lucene dependency to `build.gradle.kts` (if not already present).
   - Create a `Directory` (RAMDirectory or FSDirectory) for the index.
   - Create an `IndexWriter` with `BM25Similarity` as the similarity scorer.

3. **Missing — `index(List<DocumentChunk>)` method:**
   - Accept a list of `DocumentChunk` objects.
   - Convert each chunk to a Lucene `Document` with fields: `chunkId` (stored), `chunkText` (indexed/tokenized), `docId` (stored), `department` (stored), `sensitivity` (stored), `allowedRoles` (stored), `headingPath` (stored).
   - Call `indexWriter.addDocument(doc)` for each chunk.
   - Call `indexWriter.commit()` after batch indexing.

4. **Missing — `search(String query, String userRole, int topK)` method:**
   - Accept the query string, user's role, and number of results.
   - Build a BM25 query using `QueryParser` on the `chunkText` field.
   - Build a permission filter query: `allowedRoles` contains `userRole` OR `sensitivity = 'public'`.
   - Combine BM25 query and permission filter using `BooleanQuery`.
   - Call `indexSearcher.search(booleanQuery, topK)` to get top-K results.
   - Convert Lucene `ScoreDoc[]` to `List<SearchResult>` with BM25 scores.

5. **Missing — Permission filter construction:**
   - Build a Lucene `TermQuery` or `TermsQuery` for `allowedRoles` containing the user's role.
   - Build a `TermQuery` for `sensitivity = 'public'`.
   - Combine with `BooleanQuery.should()` clauses so either condition matches.
   - Wrap the combined permission filter with the BM25 query using `BooleanQuery.must()` for BM25 and `BooleanQuery.filter()` for permissions.

6. **Missing — Configuration via `@Value`:**
   - Index directory path, default top-K, BM25 k1 and b parameters should be readable from `application.properties`.

7. **Missing — Error handling:**
   - Wrap Lucene operations in `try-catch` so index corruption or I/O failures don't crash the pipeline.

8. **Missing — Unit Tests (`Bm25ServiceTest`):**
   - No JUnit tests yet verifying indexing, search, permission filtering, or error handling.

---

### 5. Step-by-Step Guide for Remaining Work in `Bm25Service`

Follow these steps in order (without changing `DocumentChunk` or `SearchResult` record structures):

1. **Add `@Singleton` and imports:**
   - Annotate the class with `@Singleton`.
   - Add imports for Lucene classes: `org.apache.lucene.analysis.standard.StandardAnalyzer`, `org.apache.lucene.document.Document`, `org.apache.lucene.document.Field`, `org.apache.lucene.document.StringField`, `org.apache.lucene.document.TextField`, `org.apache.lucene.index.IndexWriter`, `org.apache.lucene.index.IndexWriterConfig`, `org.apache.lucene.search.IndexSearcher`, `org.apache.lucene.search.Query`, `org.apache.lucene.search.BooleanQuery`, `org.apache.lucene.search.ScoreDoc`, `org.apache.lucene.search.TopDocs`, `org.apache.lucene.store.Directory`, `org.apache.lucene.store.RAMDirectory`, `org.apache.lucene.queryparser.classic.QueryParser`, `org.apache.lucene.search.similarities.BM25Similarity`.

2. **Initialize Lucene index in constructor or `@PostConstruct`:**
   - `private final Directory indexDirectory;`
   - `private final IndexWriter indexWriter;`
   - `private final IndexSearcher indexSearcher;`
   - Create `RAMDirectory` (or `FSDirectory` for persistent index).
   - Create `IndexWriterConfig` with `StandardAnalyzer` and `BM25Similarity`.
   - Create `IndexWriter` and `IndexSearcher`.

3. **Implement `index(List<DocumentChunk> chunks)`:**
   - For each chunk, create `Document doc = new Document();`
   - Add `StringField("chunkId", chunk.chunkId(), Field.Store.YES)` — stored, not indexed.
   - Add `TextField("chunkText", chunk.chunkText(), Field.Store.YES)` — indexed and tokenized.
   - Add `StringField("docId", chunk.docId(), Field.Store.YES)` — stored for citations.
   - Add `StringField("department", chunk.department(), Field.Store.YES)` — stored for filtering.
   - Add `StringField("sensitivity", chunk.sensitivity(), Field.Store.YES)` — stored for permission filtering.
   - Add `StringField("allowedRoles", String.join(",", chunk.allowedRoles()), Field.Store.YES)` — stored for permission filtering.
   - Call `indexWriter.addDocument(doc)`.
   - Call `indexWriter.commit()` after all chunks.
   - Reopen `IndexSearcher` with `IndexSearcher indexSearcher = new IndexSearcher(DirectoryReader.open(indexWriter));`

4. **Implement `search(String query, String userRole, int topK)`:**
   - Create `QueryParser parser = new QueryParser("chunkText", new StandardAnalyzer());`
   - `Query bm25Query = parser.parse(query);`
   - Build permission filter: `BooleanQuery permissionFilter = new BooleanQuery.Builder()`
     - `.add(new TermQuery(new Term("allowedRoles", userRole)), BooleanClause.Occur.SHOULD)`
     - `.add(new TermQuery(new Term("sensitivity", "public")), BooleanClause.Occur.SHOULD)`
     - `.build();`
   - Combine: `BooleanQuery combinedQuery = new BooleanQuery.Builder()`
     - `.add(bm25Query, BooleanClause.Occur.MUST)`
     - `.add(permissionFilter, BooleanClause.Occur.FILTER)`
     - `.build();`
   - `TopDocs topDocs = indexSearcher.search(combinedQuery, topK);`
   - Convert `topDocs.scoreDocs` to `List<SearchResult>` by looking up stored fields and creating `DocumentChunk` objects.
   - Set `keywordScore` from `scoreDoc.score`, `semanticScore = 0.0`, `fusedScore = 0.0`.

5. **Add `@Value` configuration:**
   - `@Value("${rag.bm25.k1:1.2}") float k1;`
   - `@Value("${rag.bm25.b:0.75}") float b;`
   - `@Value("${rag.top-k:5}") int defaultTopK;`

6. **Add error handling:**
   - Wrap Lucene operations in `try-catch` (`IOException`, `ParseException`).
   - Log errors and return empty list.

7. **Write JUnit tests (`Bm25ServiceTest`):**
   - Test `index()` stores chunks and they are searchable.
   - Test `search()` returns results ranked by BM25 score.
   - Test permission filter excludes restricted chunks.
   - Test that `sensitivity = 'public'` chunks are visible to all roles.
   - Test exact keyword matching (e.g., searching for a rare term returns the right chunk).

---

### 6. Verification Checklist Before Moving to Step C.6

- [ ] **`@Singleton` behavior:** Injecting `Bm25Service` into two different services gives the same instance.
- [ ] **Index persists chunks:** Indexed chunks are retrievable via keyword search.
- [ ] **Search returns top-K:** `search()` returns at most `topK` results, ordered by BM25 score.
- [ ] **Permission filter works:** Chunks with `allowedRoles` not containing the user's role AND `sensitivity != 'public'` are excluded.
- [ ] **Public chunks visible to all:** Chunks with `sensitivity = 'public'` appear in search results for any user role.
- [ ] **BM25 scores:** Each result has a non-null `DocumentChunk` and a keyword score.
- [ ] **Error handling:** If Lucene index is unavailable, `Bm25Service` catches the exception and does not crash the caller.
- [ ] **Configuration:** `@Value` fields read from `application.properties` with sensible defaults.

---

# Step C.6: Complete `HybridSearchService` (RRF Fusion + Permission Filter)

> **Note:** This section breaks down `HybridSearchService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.6: Complete `HybridSearchService` (RRF Fusion + Permission Filter)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Orchestrates hybrid search by calling both `VectorStoreService.search()` (semantic) and `Bm25Service.search()` (keyword), then fuses the results using Reciprocal Rank Fusion (RRF) to produce a single ranked list of top-K chunks. Permission filtering is applied inside both sub-searches so restricted chunks never reach the fusion step.
- **Why RRF:** RRF combines rankings without needing to tune weights between semantic and keyword scores. A chunk that ranks high in both searches gets boosted, while chunks appearing in only one list get lower scores. This is robust and simple to explain.
- **When it runs:** At query time, inside the **Query/Answer Pipeline**, after the user's question is embedded and before the prompt is built and sent to the LLM. It is called by `QaEngineService`.
- **Target output:** `List<SearchResult>` with top-K chunks, each having `semanticScore`, `keywordScore`, and `fusedScore` populated.

```
User Question + userRole
    │
    ▼  [EmbeddingService.embed(question)]
double[] queryVector
    │
    ├─────────────────────────────────────────┐
    ▼                                         ▼
VectorStoreService.search()              Bm25Service.search()
(semantic, permission-filtered)          (keyword, permission-filtered)
    │                                         │
    └─────────────────────────────────────────┘
    ▼
HybridSearchService: RRF fusion
    │
    ▼
List<SearchResult> (top-K, fused scores)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `HybridSearchService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the RRF configuration (k constant, topK) is created once and reused. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects `VectorStoreService` and `Bm25Service` so `HybridSearchService` never creates them with `new`. |
| `@Value("${key:default}")` | Micronaut annotation reading from `application.properties`. | Injects `rag.top-k` (default 5) and `rag.rrf-k` (default 60) for configuration. |
| `Reciprocal Rank Fusion (RRF)` | Ranking fusion formula: `1/(k + rank_semantic) + 1/(k + rank_keyword)` | Combines semantic and keyword rankings by position, not raw score. Chunks in both lists get boosted. |
| `Map<String, Integer>` | Hash map from chunk ID to rank position. | Used to track each chunk's rank in semantic results and keyword results separately. |
| `List<SearchResult>` | Ordered list of `SearchResult` records (chunk + scores). | Returned by `search()`; each entry has `semanticScore`, `keywordScore`, and `fusedScore` populated. |
| `Permission filter` | Applied inside both sub-services before fusion. | Ensures restricted chunks never enter the RRF fusion step — defense in depth. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `HybridSearchService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/HybridSearchService.java` (lines 1–34):

#### Step 1: Package & Imports (Lines 1–9)
- `package com.llm.app.service;` — Places the class in the service layer.
- `import io.micronaut.context.annotation.Value;` — Micronaut annotation for reading `application.properties`.
- `import jakarta.inject.Inject;` — Micronaut DI annotation for constructor injection.
- `import jakarta.inject.Singleton;` — Micronaut scope annotation for a single shared instance.
- `import com.llm.app.model.SearchResult;` — The result record type.
- `import java.util.List;` — The Java List interface.

#### Step 2: Class Declaration & Fields (Lines 11–21)
- `@Singleton` registers `HybridSearchService` as a Micronaut-managed bean.
- `private final VectorStoreService vectorStore;` — Holds the injected vector store service.
- `private final BM25Service bm25;` — Holds the injected BM25 service.
- `@Value("${rag.top-k:5}") private int topK;` — Default top-K from config (5).
- `@Value("${rag.rrf-k:60}") private int rrfK;` — RRF constant k from config (60).

#### Step 3: Constructor with `@Inject` (Lines 24–28)
- `@Inject` on the constructor tells Micronaut to resolve and pass `VectorStoreService` and `BM25Service`.
- `this.vectorStore = vectorStore;` and `this.bm25 = bm25;` store the injected dependencies.

#### Step 4: The `search()` Method (Lines 30–34)
- `public List<SearchResult> search(String query, String userRole, int k)` — Accepts query, user role, and top-K.
- Currently returns `null` — placeholder that needs full implementation.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `HybridSearchService.java`
- [x] Micronaut `@Singleton` service declaration
- [x] `@Inject` constructor accepting `VectorStoreService` and `BM25Service`
- [x] `@Value` fields for `rag.top-k` and `rag.rrf-k`
- [x] `search(String query, String userRole, int k)` method signature

#### B. List of Things To Be Implemented in `HybridSearchService.java`

1. **Missing — RRF fusion logic:**
   - Call `vectorStore.search(queryVector, userRole, N)` where N > topK (e.g., 20) to get semantic results.
   - Call `bm25Service.search(query, userRole, N)` to get keyword results.
   - Build rank maps: `Map<String, Integer> semanticRanks` and `Map<String, Integer> keywordRanks`.
   - Collect all unique chunk IDs from both result lists.
   - For each chunk ID, compute RRF score: `1.0 / (rrfK + semanticRank) + 1.0 / (rrfK + keywordRank)` where missing rank = 0 contribution.
   - Sort by RRF score descending.
   - Return top-K results.

2. **Missing — Query embedding:**
   - Inject `EmbeddingService` to embed the user's question before calling `vectorStore.search()`.
   - Or accept the pre-embedded query vector as a parameter.

3. **Missing — Score normalization:**
   - Convert semantic distance to similarity score: `semanticScore = 1.0 / (1.0 + distance)`.
   - Normalize BM25 scores to 0–1 range if needed.
   - Populate `fusedScore` on each `SearchResult`.

4. **Missing — Error handling:**
   - Wrap sub-service calls in `try-catch` so one service failure doesn't crash the entire hybrid search.
   - If one service fails, fall back to results from the other service only.

5. **Missing — Unit Tests (`HybridSearchServiceTest`):**
   - No JUnit tests yet verifying RRF fusion, score computation, or error handling.

---

### 5. Step-by-Step Guide for Remaining Work in `HybridSearchService`

Follow these steps in order (without changing `SearchResult` record structure):

1. **Add `EmbeddingService` dependency:**
   - Add `private final EmbeddingService embeddingService;` field.
   - Update `@Inject` constructor to accept `EmbeddingService` as a third parameter.
   - Add import for `com.llm.app.service.EmbeddingService`.

2. **Implement `search(String query, String userRole, int k)`:**
   - Embed the query: `double[] queryVector = embeddingService.embed(query);`
   - Get semantic results: `List<SearchResult> semanticResults = vectorStore.search(queryVector, userRole, N);` where N = Math.max(k * 3, 20).
   - Get keyword results: `List<SearchResult> keywordResults = bm25Service.search(query, userRole, N);`
   - Build rank maps from both lists.
   - Compute RRF scores for all unique chunk IDs.
   - Sort and return top-K.

3. **Build rank maps:**
   - `Map<String, Integer> semanticRanks = new HashMap<>();`
   - Iterate `semanticResults` with index i (1-based): `semanticRanks.put(result.chunk().chunkId(), i + 1);`
   - Same for `keywordRanks`.

4. **Compute RRF scores:**
   - Collect all unique chunk IDs: `Set<String> allChunkIds = new HashSet<>(semanticRanks.keySet()); allChunkIds.addAll(keywordRanks.keySet());`
   - For each chunk ID: `double rrf = 0.0; if (semanticRanks.containsKey(id)) rrf += 1.0 / (rrfK + semanticRanks.get(id)); if (keywordRanks.containsKey(id)) rrf += 1.0 / (rrfK + keywordRanks.get(id));`
   - Create `SearchResult` with the chunk from either list, `semanticScore`, `keywordScore`, and `fusedScore = rrf`.

5. **Sort and return top-K:**
   - Sort results by `fusedScore` descending.
   - Return sublist of first `k` results.

6. **Add error handling:**
   - Wrap `vectorStore.search()` and `bm25Service.search()` in `try-catch`.
   - If one fails, use results from the other only (set missing scores to 0).

7. **Write JUnit tests (`HybridSearchServiceTest`):**
   - Test RRF fusion with known ranks.
   - Test that chunks in both lists get boosted scores.
   - Test top-K limiting.
   - Test error handling when one sub-service fails.
   - (Use mocks for `VectorStoreService`, `Bm25Service`, and `EmbeddingService`.)

---

### 6. Verification Checklist Before Moving to Step C.7

- [ ] **`@Singleton` behavior:** Injecting `HybridSearchService` into two different services gives the same instance.
- [ ] **RRF fusion works:** Chunks appearing in both semantic and keyword results get higher fused scores.
- [ ] **Top-K limiting:** `search()` returns at most `k` results.
- [ ] **Permission filtering:** Both sub-services receive the user's role; restricted chunks never appear in results.
- [ ] **Score population:** Each `SearchResult` has `semanticScore`, `keywordScore`, and `fusedScore` populated.
- [ ] **Error handling:** If one sub-service fails, hybrid search still returns results from the other.
- [ ] **Configuration:** `@Value` fields for `rag.top-k` and `rag.rrf-k` read from `application.properties`.

---

# Step C.7: Complete `QaEngineService` (Orchestrate Search → LLM → Response)

> **Note:** This section breaks down `QaEngineService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.7: Complete `QaEngineService` (Orchestrate Search → LLM → Response)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Orchestrates the full QA pipeline: accepts a `QaRequest` (question + user role), calls `HybridSearchService.search()` to get permitted chunks, builds a grounded prompt with citation instructions, calls the LLM via `ChatModel`, parses the answer for citation markers, and returns a `QaResponse` with answer, citations, grounded flag, and trace ID.
- **Why a dedicated orchestrator:** The QA engine coordinates multiple services (search, LLM, tracing) and implements business logic (groundedness check, citation extraction, refusal handling). It is the "brain" of the query pipeline.
- **When it runs:** At query time, called by `RagController` when a user POSTs to `/api/ask`. It is the entry point for Part B of the assignment.
- **Target output:** `QaResponse` record with `question`, `userRole`, `answer`, `citations`, `grounded`, `traceId` — matching the required JSON output format from `problem_statement.md`.

```
QaRequest (question, userRole)
    │
    ▼  [TracingService.startTrace()]
Trace started (trace_id generated)
    │
    ▼  [HybridSearchService.search()]
List<SearchResult> (top-K permitted chunks)
    │
    ▼  [PromptBuilder]
Prompt with context + citation instructions
    │
    ▼  [ChatModel.chat()]
LLM answer with [1], [2] citation markers
    │
    ▼  [CitationParser + GroundednessCheck]
QaResponse (answer, citations, grounded, traceId)
    │
    ▼  [TracingService.finishTrace()]
Trace completed with latency
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `QaEngineService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the QA engine is created once and reused across all requests. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects `HybridSearchService`, `ChatModel`, `TracingService` so `QaEngineService` never creates them with `new`. |
| `ChatModel` | LangChain4j interface for sending messages to an LLM. | Called with the built prompt to generate the answer. |
| `QaRequest` | Java `record` with `question` and `userRole` fields. | Input to the QA engine; validated by Micronaut via `@Valid` in the controller. |
| `QaResponse` | Java `record` with `question`, `userRole`, `answer`, `citations`, `grounded`, `traceId`. | Output of the QA engine; automatically serialized to JSON by Jackson. |
| `Citation` | Java `record` with `ref`, `docId`, `title`, `chunkId`, `excerpt`. | Represents a cited source in the answer; extracted from LLM output using regex on `[1]`, `[2]` markers. |
| `String.replaceAll(regex, replacement)` | Regex-based string replacement. | Used to replace `[1]`, `[2]` citation markers in the LLM answer with actual citation references. |
| `Pattern` / `Matcher` | Java regex classes for finding patterns in text. | Used to find citation markers like `\[(\d+)\]` in the LLM answer and map them to `Citation` objects. |
| `boolean grounded` | Flag indicating whether the answer is supported by retrieved context. | Set to `false` when the LLM returns a refusal ("I don't have enough information") or when no chunks were retrieved. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `QaEngineService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/QaEngineService.java` (lines 1–20):

#### Step 1: Package & Imports (Lines 1–5)
- `package com.llm.app.service;` — Places the class in the service layer.
- `import dev.langchain4j.model.chat.ChatModel;` — LangChain4j interface for LLM chat.
- `import jakarta.inject.Inject;` — Micronaut DI annotation.
- `import jakarta.inject.Singleton;` — Micronaut scope annotation.

#### Step 2: Class Declaration & Field (Lines 7–10)
- `@Singleton` registers `QaEngineService` as a Micronaut-managed bean.
- `private final ChatModel chatModel;` — Holds the injected LLM chat model.

#### Step 3: Constructor with `@Inject` (Lines 12–15)
- `@Inject` on the constructor tells Micronaut to resolve and pass `ChatModel`.
- `this.chatModel = chatModel;` stores the injected provider.

#### Step 4: The `generateAnswer(String prompt)` Method (Lines 17–20)
- `public String generateAnswer(String prompt)` — Accepts a prompt string and returns the LLM's response string.
- `String response = chatModel.chat(prompt);` — Sends the prompt to the LLM.
- `return response;` — Returns the raw LLM output.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `QaEngineService.java`
- [x] Micronaut `@Singleton` service declaration
- [x] `@Inject` constructor accepting `ChatModel`
- [x] `generateAnswer(String prompt)` method delegating to `chatModel.chat()`

#### B. List of Things To Be Implemented in `QaEngineService.java`

1. **Missing — Full `answer(QaRequest)` method:**
   - Accept `QaRequest request` and return `QaResponse`.
   - Orchestrate the full pipeline: trace → search → prompt → LLM → citations → response.

2. **Missing — `HybridSearchService` dependency:**
   - Inject `HybridSearchService` to retrieve permitted chunks.
   - Call `hybridSearchService.search(request.question(), request.userRole(), topK)`.

3. **Missing — `TracingService` dependency:**
   - Inject `TracingService` to record trace_id, latency, and stage timings.
   - Call `tracingService.startTrace()` at the beginning and `tracingService.finishTrace()` at the end.

4. **Missing — Prompt builder:**
   - Construct a prompt that includes retrieved chunk text, citation instructions, and a refusal instruction.
   - Example: "Answer using only this context. Cite sources with [1], [2]. If unsupported, say 'I don't have enough information.'"

5. **Missing — Citation extraction:**
   - Parse the LLM answer for `[1]`, `[2]` markers using regex.
   - Map each marker to the corresponding `SearchResult` chunk to build `Citation` objects.
   - Include `excerpt` from the chunk text.

6. **Missing — Groundedness check:**
   - If no chunks were retrieved, set `grounded = false` and return refusal answer.
   - If the LLM answer contains refusal phrases, set `grounded = false`.

7. **Missing — `QaResponse` construction:**
   - Build `QaResponse(request.question(), request.userRole(), answer, citations, grounded, traceId)`.

8. **Missing — Unit Tests (`QaEngineServiceTest`):**
   - No JUnit tests yet verifying the full pipeline, citation extraction, or refusal handling.

---

### 5. Step-by-Step Guide for Remaining Work in `QaEngineService`

Follow these steps in order (without changing `QaRequest`, `QaResponse`, or `Citation` record structures):

1. **Add dependencies and imports:**
   - Add `private final HybridSearchService hybridSearch;` field.
   - Add `private final TracingService tracingService;` field.
   - Add `private final ChatModel chatModel;` field (already exists).
   - Update `@Inject` constructor to accept all three.
   - Add imports for `com.llm.app.model.QaRequest`, `com.llm.app.model.QaResponse`, `com.llm.app.model.Citation`, `com.llm.app.model.SearchResult`, `java.util.List`, `java.util.ArrayList`, `java.util.regex.Pattern`, `java.util.regex.Matcher`.

2. **Implement `answer(QaRequest request)`:**
   - `String traceId = tracingService.startTrace(request.question(), request.userRole());`
   - `List<SearchResult> results = hybridSearch.search(request.question(), request.userRole(), topK);`
   - `String prompt = buildPrompt(request.question(), results);`
   - `String answer = chatModel.chat(prompt);`
   - `List<Citation> citations = extractCitations(answer, results);`
   - `boolean grounded = isGrounded(answer, results);`
   - `tracingService.finishTrace(traceId, answer, citations, latency);`
   - `return new QaResponse(request.question(), request.userRole(), answer, citations, grounded, traceId);`

3. **Implement `buildPrompt(String question, List<SearchResult> results)`:**
   - Build context string from results: each chunk prefixed with its citation number `[1]`, `[2]`, etc.
   - Include instruction: "Answer using only the provided context. Cite sources with [1], [2]. If the context does not contain enough information, reply exactly: 'I don't have enough information to answer that.'"
   - Append the question at the end.

4. **Implement `extractCitations(String answer, List<SearchResult> results)`:**
   - Use `Pattern.compile("\\[(\\d+)\\]")` to find citation markers.
   - For each match, map the number to `results.get(number - 1)`.
   - Build `Citation(ref, docId, title, chunkId, excerpt)` where excerpt is a snippet from the chunk text.
   - Return `List<Citation>`.

5. **Implement `isGrounded(String answer, List<SearchResult> results)`:**
   - If `results.isEmpty()`, return `false`.
   - If answer contains refusal phrases ("I don't have enough information", "cannot answer", etc.), return `false`.
   - Otherwise return `true`.

6. **Add `@Value` configuration:**
   - `@Value("${rag.top-k:5}") int topK;`

7. **Write JUnit tests (`QaEngineServiceTest`):**
   - Test `answer()` with mocks for all dependencies.
   - Test citation extraction from LLM output with `[1]`, `[2]` markers.
   - Test groundedness: no results → grounded=false; refusal answer → grounded=false.
   - Test `QaResponse` construction with correct fields.

---

### 6. Verification Checklist Before Moving to Step C.8

- [ ] **`@Singleton` behavior:** Injecting `QaEngineService` into two different services gives the same instance.
- [ ] **Full pipeline:** `answer()` calls trace → search → prompt → LLM → citations → response in order.
- [ ] **Citation extraction:** `[1]`, `[2]` markers in LLM output are mapped to correct `Citation` objects.
- [ ] **Groundedness:** No retrieved chunks → `grounded = false`; refusal answer → `grounded = false`.
- [ ] **QaResponse format:** Matches the required JSON output from `problem_statement.md` (question, userRole, answer, citations, grounded, traceId).
- [ ] **Permission enforcement:** `HybridSearchService` receives the user's role; restricted chunks never reach the LLM.
- [ ] **Tracing:** `traceId` is generated and included in the response.

---

# Step C.8: Complete `TracingService` (trace_id, Latency, Stage Recording)

> **Note:** This section breaks down `TracingService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.8: Complete `TracingService` (trace_id, Latency, Stage Recording)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Generates unique `trace_id` values, records latency for each pipeline stage (embedding, search, LLM, total), and assembles a complete `Trace` record that is returned with every answer. This enables end-to-end debugging of any RAG answer.
- **Why tracing:** In a production RAG system, you need to know why an answer was good or bad. Tracing records the question, user role, access filters, retrieved chunks with scores, the prompt, the final answer, and per-stage latency — all tied to a unique `trace_id`.
- **When it runs:** At query time, called by `QaEngineService` at the start (`startTrace()`) and end (`finishTrace()`) of each answer, with `recordStage()` calls in between for each pipeline stage.
- **Target output:** `Trace` record with `traceId`, `question`, `userRole`, `accessFilters`, `retrievedChunks`, `prompt`, `answer`, `citations`, `latencyMs`, `stageLatencies`.

```
QaEngineService.answer()
    │
    ▼  [TracingService.startTrace(question, userRole)]
traceId = "tr_8f3a21", startTime = System.currentTimeMillis()
    │
    ▼  [TracingService.recordStage("embedding", startTime, endTime)]
stageLatencies.put("embedding", 45L)
    │
    ▼  [TracingService.recordStage("search", startTime, endTime)]
stageLatencies.put("search", 120L)
    │
    ▼  [TracingService.finishTrace(traceId, answer, citations, totalLatency)]
Trace record completed and returned
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `TracingService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the tracing service is created once and reused across all requests. |
| `UUID.randomUUID()` | Java method for generating universally unique identifiers. | Creates the `traceId` (e.g., `"tr_8f3a21"`) for each answer. |
| `System.currentTimeMillis()` | Java method returning current time in milliseconds. | Used to measure stage latency: `endTime - startTime`. |
| `Map<String, Long>` | Hash map from stage name to latency in milliseconds. | Stores per-stage timing (embedding, search, LLM, total). |
| `Trace` | Java `record` with trace details. | The output data structure: `traceId`, `question`, `userRole`, `accessFilters`, `retrievedChunks`, `prompt`, `answer`, `citations`, `latencyMs`, `stageLatencies`. |
| `List<SearchResult>` | Ordered list of search results. | Stored in `Trace.retrievedChunks` for debugging which chunks were retrieved. |
| `List<Citation>` | Ordered list of citations. | Stored in `Trace.citations` for debugging which sources were cited. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `TracingService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/TracingService.java` (lines 1–3):

#### Step 1: Package Declaration (Line 1)
- `package com.llm.app.service;` — Places the class in the service layer.

#### Step 2: Class Declaration (Lines 2–3)
- `public class TracingService { }` — An empty class placeholder. No `@Singleton`, no fields, no methods. This is a skeleton that needs full implementation.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `TracingService.java`
- [ ] None — the class is an empty placeholder (`public class TracingService { }`)

#### B. List of Things To Be Implemented in `TracingService.java`

1. **Missing — `@Singleton` annotation:**
   - Add `@Singleton` so Micronaut creates one shared instance.

2. **Missing — `startTrace()` method:**
   - Generate `traceId` using `UUID.randomUUID()`.
   - Record `startTime = System.currentTimeMillis()`.
   - Return `traceId` (and store start time internally for later latency calculation).

3. **Missing — `recordStage()` method:**
   - Accept stage name, start time, and end time.
   - Compute `latencyMs = endTime - startTime`.
   - Store in `Map<String, Long> stageLatencies`.

4. **Missing — `finishTrace()` method:**
   - Accept `traceId`, `answer`, `citations`, and total latency.
   - Build and return a complete `Trace` record with all fields.

5. **Missing — `Trace` record import:**
   - Import `com.llm.app.model.Trace` and `com.llm.app.model.SearchResult` and `com.llm.app.model.Citation`.

6. **Missing — Thread safety:**
   - If tracing state is stored in instance fields, ensure thread safety (or use thread-local storage for concurrent requests).

7. **Missing — Unit Tests (`TracingServiceTest`):**
   - No JUnit tests yet verifying trace_id generation, stage recording, or trace completion.

---

### 5. Step-by-Step Guide for Remaining Work in `TracingService`

Follow these steps in order (without changing `Trace`, `SearchResult`, or `Citation` record structures):

1. **Add `@Singleton` and imports:**
   - Annotate the class with `@Singleton`.
   - Add imports for `java.util.UUID`, `java.util.Map`, `java.util.HashMap`, `java.util.List`, `java.util.ArrayList`, `com.llm.app.model.Trace`, `com.llm.app.model.SearchResult`, `com.llm.app.model.Citation`.

2. **Add fields:**
   - `private final Map<String, Long> stageLatencies = new HashMap<>();` — or use a thread-local approach for concurrent request safety.
   - Consider `private final ThreadLocal<Long> startTime = ThreadLocal.withInitial(() -> System.currentTimeMillis());` for per-request timing.

3. **Implement `startTrace(String question, String userRole)`:**
   - `String traceId = "tr_" + UUID.randomUUID().toString().substring(0, 8);`
   - Store `startTime` (in a field or thread-local).
   - Return `traceId`.

4. **Implement `recordStage(String stageName, long startTime, long endTime)`:**
   - `long latencyMs = endTime - startTime;`
   - `stageLatencies.put(stageName, latencyMs);`

5. **Implement `finishTrace(String traceId, String answer, List<Citation> citations, long totalLatencyMs)`:**
   - Build `Trace trace = new Trace(traceId, question, userRole, accessFilters, retrievedChunks, prompt, answer, citations, totalLatencyMs, stageLatencies);`
   - Return `trace`.
   - Clear stage latencies for next request.

6. **Add access filter recording:**
   - Store the permission filter applied (e.g., `"allowed_roles contains 'employee' OR sensitivity = 'public'"`) in the trace.

7. **Write JUnit tests (`TracingServiceTest`):**
   - Test `startTrace()` returns a non-null, unique trace ID.
   - Test `recordStage()` correctly computes and stores latency.
   - Test `finishTrace()` returns a complete `Trace` record with all fields.
   - Test that trace IDs are unique across multiple calls.

---

### 6. Verification Checklist Before Moving to Step C.9

- [ ] **`@Singleton` behavior:** Injecting `TracingService` into two different services gives the same instance.
- [ ] **Trace ID generation:** `startTrace()` returns a unique ID for each call.
- [ ] **Stage latency:** `recordStage()` correctly computes `endTime - startTime`.
- [ ] **Trace completeness:** `finishTrace()` returns a `Trace` with all required fields (traceId, question, userRole, accessFilters, retrievedChunks, prompt, answer, citations, latencyMs, stageLatencies).
- [ ] **Thread safety:** Concurrent requests do not interfere with each other's trace data.

---

# Step C.9: Complete `RagController` (HTTP Endpoint)

> **Note:** This section breaks down `RagController` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.9: Complete `RagController` (HTTP Endpoint)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Exposes the `POST /api/ask` HTTP endpoint that accepts a `QaRequest` (question + user role) as JSON, delegates to `QaEngineService.answer()`, and returns the `QaResponse` as JSON. It is the only HTTP controller in the system and the entry point for all RAG queries.
- **Why Micronaut Controller:** Micronaut automatically handles JSON deserialization (request body → `QaRequest` record) and serialization (`QaResponse` record → JSON response) via Jackson. No manual JSON parsing needed.
- **When it runs:** At query time, when an HTTP client sends a POST request to `/api/ask` with a JSON body like `{"question": "...", "user_role": "..."}`.
- **Target output:** HTTP 200 with JSON body matching the required output format from `problem_statement.md` (question, userRole, answer, citations, grounded, traceId). HTTP 400 if validation fails.

```
HTTP POST /api/ask
Body: {"question": "What is the meal limit?", "user_role": "employee"}
    │
    ▼  [RagController.ask(@Valid QaRequest)]
QaRequest (question, userRole)
    │
    ▼  [QaEngineService.answer(request)]
QaResponse (answer, citations, grounded, traceId)
    │
    ▼  [Jackson serialization]
HTTP 200: {"question": "...", "userRole": "employee", "answer": "...", "citations": [...], "grounded": true, "traceId": "..."}
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `RagController` |
|---|---|---|
| `@Controller("/api")` | Micronaut annotation marking the class as an HTTP controller with base path `/api`. | All methods in this class are exposed under `/api/...` paths. |
| `@Post("/ask")` | Micronaut annotation marking a method as handling HTTP POST to `/ask`. | Combined with `@Controller("/api")`, this exposes `POST /api/ask`. |
| `@Valid` | Jakarta Validation annotation triggering automatic validation of the method parameter. | Micronaut validates `QaRequest` constraints (`@NotBlank` on question and userRole) before calling the method. Returns 400 if invalid. |
| `QaRequest` | Java `record` with `@NotBlank` constraints on `question` and `userRole`. | Automatically deserialized from JSON request body by Micronaut + Jackson. |
| `QaResponse` | Java `record` with answer, citations, grounded, traceId. | Automatically serialized to JSON response by Micronaut + Jackson. |
| `@Inject` | Tells Micronaut to automatically pass dependencies into the constructor. | Injects `QaEngineService` so the controller never creates it with `new`. |
| `System.Logger` | Java 9+ minimal logging API. | Used for logging request details and errors. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `RagController.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/controller/RagController.java` (lines 1–22):

#### Step 1: Package & Imports (Lines 1–7)
- `package com.llm.app.controller;` — Places the class in the controller package.
- `import io.micronaut.http.annotation.Controller;` — Micronaut controller annotation.
- `import io.micronaut.http.annotation.Get;` — Micronaut GET annotation.
- `import io.micronaut.http.annotation.Post;` — Micronaut POST annotation.
- `import jakarta.validation.Valid;` — Jakarta validation annotation.
- `import org.slf4j.LoggerFactory;` — SLF4J logger factory (note: uses `System.Logger` wrapper).

#### Step 2: Class Declaration (Lines 9–10)
- `@Controller("/api")` registers the class as a Micronaut controller with base path `/api`.
- `public class RagController` — The controller class.

#### Step 3: Logger Field (Line 11)
- `private static final System.Logger logger = (System.Logger) LoggerFactory.getLogger(RagController.class);` — Creates a logger (using Java's `System.Logger` bridge from SLF4J).

#### Step 4: `rag()` GET Endpoint (Lines 13–16)
- `@Get("/rag")` — Handles GET to `/api/rag`.
- Returns `"Hello World!"` — Placeholder that should be removed.

#### Step 5: `ask()` POST Endpoint (Lines 18–21)
- `@Post("/ask")` — Handles POST to `/api/ask`.
- `public <QaRequest> String ask(@Valid QaRequest request)` — **Incorrect:** uses generic type `<QaRequest>` instead of the actual `QaRequest` record, and returns `String` instead of `QaResponse`.
- Returns `"Hello World!"` — Placeholder that should be replaced with actual QA logic.

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `RagController.java`
- [x] `@Controller("/api")` annotation
- [x] `@Get("/rag")` placeholder endpoint
- [x] `@Post("/ask")` placeholder endpoint (with incorrect generic type and return type)
- [x] Logger field

#### B. List of Things To Be Implemented in `RagController.java`

1. **Missing — Fix `ask()` method signature:**
   - Change `public <QaRequest> String ask(@Valid QaRequest request)` to `public QaResponse ask(@Valid QaRequest request)`.
   - Import `com.llm.app.model.QaRequest` and `com.llm.app.model.QaResponse`.

2. **Missing — `@Inject` constructor with `QaEngineService`:**
   - Add `private final QaEngineService qaEngine;` field.
   - Add `@Inject public RagController(QaEngineService qaEngine) { this.qaEngine = qaEngine; }`.

3. **Missing — Implement `ask()` method body:**
   - Call `qaEngine.answer(request)` and return the result.
   - Remove the `rag()` placeholder endpoint (or keep it as a health check).

4. **Missing — Error handling:**
   - Add `@Error` or exception handler for service-level errors (return HTTP 500 with error message).

5. **Missing — Unit Tests (`RagControllerTest`):**
   - No JUnit tests yet verifying the endpoint, validation, or response format.

---

### 5. Step-by-Step Guide for Remaining Work in `RagController`

Follow these steps in order (without changing `QaRequest` or `QaResponse` record structures):

1. **Add imports:**
   - `import com.llm.app.model.QaRequest;`
   - `import com.llm.app.model.QaResponse;`
   - `import com.llm.app.service.QaEngineService;`
   - `import jakarta.inject.Inject;`

2. **Add `QaEngineService` field and constructor:**
   - `private final QaEngineService qaEngine;`
   - `@Inject public RagController(QaEngineService qaEngine) { this.qaEngine = qaEngine; }`

3. **Fix `ask()` method:**
   - Change signature to `public QaResponse ask(@Valid QaRequest request)`.
   - Body: `return qaEngine.answer(request);`

4. **Remove or repurpose `rag()` endpoint:**
   - Either delete `@Get("/rag")` or change it to a health check returning status.

5. **Add error handling (optional):**
   - Add `@io.micronaut.http.annotation.Error` method or use `@ControllerAdvice` for global error handling.

6. **Write JUnit tests (`RagControllerTest`):**
   - Test `POST /api/ask` with valid JSON returns 200 and correct `QaResponse`.
   - Test `POST /api/ask` with missing question returns 400.
   - Test `POST /api/ask` with missing user_role returns 400.
   - (Use Micronaut's `EmbeddedServer` or `HttpClient` for integration testing.)

---

### 6. Verification Checklist Before Moving to Step C.10

- [ ] **`@Inject` behavior:** `QaEngineService` is injected into `RagController` via constructor.
- [ ] **Endpoint exposed:** `POST /api/ask` accepts JSON body and returns JSON response.
- [ ] **Validation works:** Missing `question` or `user_role` returns HTTP 400.
- [ ] **Response format:** JSON matches `QaResponse` record (question, userRole, answer, citations, grounded, traceId).
- [ ] **Delegation:** Controller calls `qaEngine.answer(request)` and returns the result.

---

# Step C.10: Complete `DocumentLoaderService` (PDF/DOCX/TXT Loading)

> **Note:** This section breaks down `DocumentLoaderService` into step-by-step, line-by-line, concept-by-concept implementation explanations (without writing the solution code for you), so you understand *what* to write, *why* each line exists, and *how* the Java concepts work together.

---

## Step C.10: Complete `DocumentLoaderService` (PDF/DOCX/TXT Loading)

### 1. Big Picture: What, Why, When, and Data Flow

- **What it does:** Reads PDF, DOCX, TXT, and MD files from a folder, extracts their text content and metadata (title, file type), and returns `List<RawDocument>` objects. It is the entry point of the ingestion pipeline.
- **Why a dedicated service:** Different file types require different libraries (PDFBox for PDF, POI for DOCX, plain `Files.readString()` for TXT/MD). Centralizing file loading in one service means you handle encoding, file walking, and error handling in one place.
- **When it runs:** At the start of the **Ingestion Pipeline**, before `ChunkingService` processes the documents. Typically run once on startup or when new documents are added.
- **Target output:** `List<RawDocument>` where each `RawDocument` has `fileName`, `filePath`, `content`, `title`, and `fileType`.

```
Folder of documents
    │
    ▼  [DocumentLoaderService.loadDocuments(folder)]
List<RawDocument> (fileName, filePath, content, title, fileType)
    │
    ▼  [ChunkingService.chunk()]
List<DocumentChunk> (with headingPath, chunkText, embedding = null)
```

---

### 2. Word-by-Word Breakdown of the Core Java Concepts Used

| Concept / Syntax | Word-by-Word Meaning | Role in `DocumentLoaderService` |
|---|---|---|
| `@Singleton` | Micronaut annotation creating **one** shared instance at startup. | Ensures the document loader is created once and reused. |
| `Files.walk(Path)` | Java NIO method for recursively walking a directory tree. | Returns a `Stream<Path>` of all files in the folder, including subdirectories. |
| `Stream<Path>` | Java Stream of file paths. | Used with `filter(Files::isRegularFile)` to select only regular files (not directories). |
| `Files.readString(Path)` | Java NIO method for reading a text file into a String. | Used for TXT and MD files. Not suitable for PDF/DOCX (binary formats). |
| `Apache PDFBox` | Java library for reading PDF files. | `PDDocument.load(file)` opens a PDF; `PDFTextStripper.getText()` extracts text. |
| `Apache POI` | Java library for reading Microsoft Office files. | `XWPFDocument(file)` opens a DOCX; `XWPFWordExtractor.extractText()` extracts text. |
| `RawDocument` | Java `record` with `fileName`, `filePath`, `content`, `title`, `fileType`. | Output of the loader; each document is wrapped in this record. |
| `try-with-resources` | Java construct for automatic resource cleanup. | Ensures `PDDocument`, `XWPFDocument`, and `Stream<Path>` are closed after use. |

---

### 3. Step-by-Step Walkthrough of What Is Currently Done in `DocumentLoaderService.java`

This walks through what is **currently written** in `src/main/java/com/llm/app/service/DocumentLoaderService.java` (lines 1–45):

#### Step 1: Package & Imports (Lines 1–8)
- `package com.llm.app.service;` — Places the class in the service layer.
- `import com.llm.app.model.RawDocument;` — The output record type.
- `import jakarta.inject.Singleton;` — Micronaut scope annotation.
- `import java.nio.file.*;` — Java NIO file operations (`Files`, `Path`, `Paths`).
- `import java.util.*;` — Java collections (`List`, `ArrayList`).
- `import java.util.stream.*;` — Java streams (`Stream`).

#### Step 2: Class Declaration (Lines 10–11)
- `@Singleton` registers `DocumentLoaderService` as a Micronaut-managed bean.
- `public class DocumentLoaderService` — The loader class.

#### Step 3: `loadDocuments(Path folder)` Method (Lines 13–40)
- `public List<RawDocument> loadDocuments(Path folder)` — Accepts a folder path and returns a list of raw documents.
- `Files.walk(folder)` — Recursively walks the folder.
- `.filter(Files::isRegularFile)` — Selects only regular files.
- `.forEach(filePath -> { ... })` — Processes each file.
- Extracts `fileName`, `title` (filename without extension), `fileType` (extension).
- Filters for supported types: `txt`, `md`, `pdf`, `docx`.
- Reads content with `Files.readString(filePath)` (works for TXT/MD, not PDF/DOCX).
- Creates `RawDocument` and adds to list.
- Catches exceptions and skips failed files.

#### Step 4: `getFileType(String fileName)` Helper (Lines 42–45)
- Extracts the file extension from the filename (everything after the last `.`).
- Returns lowercase extension (e.g., `"pdf"`, `"docx"`, `"txt"`).

---

### 4. Status Audit: What Is Implemented vs. What Is To Be Implemented

#### A. List of Things Currently Implemented in `DocumentLoaderService.java`
- [x] Micronaut `@Singleton` service declaration
- [x] `loadDocuments(Path folder)` method with `Files.walk()` and filtering
- [x] Support for TXT and MD files via `Files.readString()`
- [x] File type detection from extension
- [x] Basic exception handling (skip failed files)

#### B. List of Things To Be Implemented in `DocumentLoaderService.java`

1. **Missing — PDF support (Apache PDFBox):**
   - Add `org.apache.pdfbox:pdfbox` dependency to `build.gradle.kts`.
   - For `.pdf` files, use `PDDocument.load(file)` and `PDFTextStripper` to extract text.
   - Close the `PDDocument` after extraction.

2. **Missing — DOCX support (Apache POI):**
   - Add `org.apache.poi:poi-ooxml` dependency to `build.gradle.kts`.
   - For `.docx` files, use `XWPFDocument(file)` and `XWPFWordExtractor` to extract text.
   - Close the `XWPFDocument` after extraction.

3. **Missing — Structure-aware heading extraction (for PDF/DOCX):**
   - For DOCX: detect heading styles (`Heading 1`, `Heading 2`) and convert to `# ` / `## ` Markdown so `ChunkingService` can parse them.
   - For PDF: detect large/bold text as potential headings and convert to Markdown headings.
   - This enables `ChunkingService` to handle all 4 file types uniformly.

4. **Missing — Metadata extraction:**
   - Extract document title from PDF/DOCX metadata (not just filename).
   - Extract `lastUpdated` from file's last modified timestamp (`Files.getLastModifiedTime()`).

5. **Missing — Fail-secure defaults:**
   - If a document has no declared access rules, default to most restrictive (never public).
   - This should be coordinated with `ChunkingService`'s fail-secure metadata defaults.

6. **Missing — Error handling improvements:**
   - Log which files failed and why (instead of silently skipping).
   - Continue processing other files even if one fails.

7. **Missing — Unit Tests (`DocumentLoaderServiceTest`):**
   - No JUnit tests yet verifying loading of TXT, MD, PDF, DOCX files.

---

### 5. Step-by-Step Guide for Remaining Work in `DocumentLoaderService`

Follow these steps in order (without changing `RawDocument` record structure):

1. **Add dependencies to `build.gradle.kts`:**
   - `implementation("org.apache.pdfbox:pdfbox:2.0.31")` — for PDF text extraction.
   - `implementation("org.apache.poi:poi-ooxml:5.2.3")` — for DOCX text extraction.

2. **Add imports:**
   - `org.apache.pdfbox.pdmodel.PDDocument;`
   - `org.apache.pdfbox.text.PDFTextStripper;`
   - `org.apache.poi.xwpf.usermodel.XWPFDocument;`
   - `org.apache.poi.xwpf.extractor.XWPFWordExtractor;`
   - `java.nio.file.attribute.BasicFileAttributes;`
   - `java.time.Instant;`

3. **Implement PDF text extraction:**
   - In the `forEach` block, add a branch for `"pdf".equals(fileType)`:
     ```java
     try (PDDocument doc = PDDocument.load(filePath.toFile())) {
         PDFTextStripper stripper = new PDFTextStripper();
         content = stripper.getText(doc);
     }
     ```

4. **Implement DOCX text extraction:**
   - In the `forEach` block, add a branch for `"docx".equals(fileType)`:
     ```java
     try (XWPFDocument doc = new XWPFDocument(Files.newInputStream(filePath))) {
         XWPFWordExtractor extractor = new XWPFWordExtractor(doc);
         content = extractor.extractText();
     }
     ```

5. **Add structure-aware heading conversion (for ChunkingService compatibility):**
   - For DOCX: iterate paragraphs, check `paragraph.getStyle()` for heading styles, prepend `# ` or `## ` to heading text.
   - For PDF: detect font size/boldness as heading indicators (advanced; optional for MVP).
   - Insert converted headings into the content string so `ChunkingService` can parse them.

6. **Extract file metadata:**
   - `BasicFileAttributes attrs = Files.readAttributes(filePath, BasicFileAttributes.class);`
   - `Instant lastModified = attrs.lastModifiedTime().toInstant();`
   - Pass to `RawDocument` or store separately for `ChunkingService` metadata.

7. **Improve error handling:**
   - Log the filename and exception message for failed files.
   - Use `try-catch` around each file type's extraction logic separately.

8. **Write JUnit tests (`DocumentLoaderServiceTest`):**
   - Test loading a TXT file returns correct content and title.
   - Test loading an MD file returns correct content.
   - Test loading a PDF file extracts text correctly.
   - Test loading a DOCX file extracts text correctly.
   - Test unsupported file types are skipped.
   - Test non-existent folder returns empty list.

---

### 6. Verification Checklist Before Moving to Part B

- [ ] **`@Singleton` behavior:** Injecting `DocumentLoaderService` into two different services gives the same instance.
- [ ] **TXT/MD loading:** `Files.readString()` correctly reads text files.
- [ ] **PDF loading:** Apache PDFBox extracts text from PDF files.
- [ ] **DOCX loading:** Apache POI extracts text from DOCX files.
- [ ] **File type detection:** Extensions are correctly identified (txt, md, pdf, docx).
- [ ] **Title extraction:** Filename without extension is used as title.
- [ ] **Error handling:** Failed files are skipped without crashing the loader.
- [ ] **Unsupported types:** Non-supported extensions are filtered out.

---

## Part A Complete — Ingestion Pipeline

All service layer steps (C.2 through C.10) are now planned:

| Step | Service | Responsibility | Status |
|------|---------|---------------|--------|
| C.2 | `ChunkingService` | Structure-aware chunking by headings/sections/tables | Planned |
| C.3 | `EmbeddingService` | Text → vector via LangChain4j `EmbeddingModel` | Planned |
| C.4 | `VectorStoreService` | pgvector storage + similarity search | Planned |
| C.5 | `Bm25Service` | BM25 keyword search index | Planned |
| C.6 | `HybridSearchService` | RRF fusion + permission filter | Planned |
| C.7 | `QaEngineService` | Orchestrate search → LLM → response | Planned |
| C.8 | `TracingService` | trace_id, latency, stage recording | Planned |
| C.9 | `RagController` | HTTP endpoint `POST /api/ask` | Planned |
| C.10 | `DocumentLoaderService` | PDF/DOCX/TXT loading | Planned |

**Next:** Proceed to **Part B** — Build the QA engine (cited answers, permissions, tracing), create the eval suite (25+ questions, metrics, CI), create the dataset (30+ documents, 4+ departments), and create Jupyter notebook experiments.
