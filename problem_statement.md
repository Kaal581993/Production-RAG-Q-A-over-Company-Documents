# Production RAG Q&A over Company Documents

An eval suite runs in CI and catches quality regressions before they ship.

## Skills you will gain

* Search that combines keywords and meaning

* Answers grounded in cited sources

* Permission-aware retrieval

* Building an answer-quality eval suite

* Tracing every answer end to end

* Document ingestion and chunking pipelines

## Learning Objectives

By the end of this assignment you will be able to:

* Ingest PDF, DOCX and Markdown documents and chunk them by structure (headings, sections, tables) instead of fixed-size windows

* Combine keyword search (BM25) and semantic search into one hybrid ranking

* Generate answers that cite the exact document and chunk behind every claim, and decline when the sources do not support an answer

* Enforce role-based access inside retrieval, so restricted text never reaches the model

* Build an eval suite that measures retrieval, answer quality, permission safety and latency, and run it in CI

* Trace every answer from question to final output, so any result can be debugged

## Part A: Ingestion and Retrieval Setup (50%)

Create `rag_pipeline.py`. It turns a folder of company documents into a searchable, access-controlled index.

### 1. Document processing pipeline

* Load documents (PDF, DOCX, TXT/MD) using the file system tools from Milestone 1

* Chunk intelligently: keep headings, sections and tables intact, and attach the heading path (for example, `Travel Policy > Meals`) to every chunk

* Generate embeddings with an OpenAI, Cohere or Hugging Face model

* Store chunks and embeddings in a vector database (ChromaDB, Pinecone or Weaviate)

### 2. Metadata and access control

Store these fields with every chunk so they can be filtered at query time:

| Field | Purpose | 
| ----- | ----- | 
| `doc_id` | Stable identifier used in citations | 
| `title` | Human-readable source name | 
| `department` | Finance, HR, Engineering, Legal, IT | 
| `sensitivity` | Public, internal, confidential or restricted | 
| `allowed_roles` | Roles that may read the chunk (for example, finance, exec) | 
| `last_updated` | Document date | 

> **Note:** A document with no declared access rules must default to the most restrictive setting, never to public.

### 3. Hybrid search

* Build a keyword index (BM25) over the same chunks

* Combine semantic and keyword rankings into one list, for example with reciprocal rank fusion

* Return the top K chunks ($K=5$)

* **Optional:** add a reranking step and report whether it helps

## Part B: Answers, Permissions, Tracing and Evals (50%)

Create `qa_engine.py` and an `evals/` folder. This part turns retrieval into trustworthy answers and proves they stay trustworthy.

### 1. Cited answers

* Accept `(question, user_role)` as input

* Every claim in the answer cites a `doc_id` and a chunk

* When the retrieved context does not support an answer, reply `"I don't have enough information"` instead of guessing

### 2. Permission-aware retrieval

* Apply the access filter inside the retrieval query, before any text reaches the model

* Filtering the finished answer is not enough on its own

* An intern asking about Q3 revenue must get a refusal, not a partial answer

### 3. Tracing

Record one trace per answer containing:

* The question and user role

* The access filters applied

* Retrieved chunks with their semantic and keyword scores

* The prompt sent to the model

* The final answer and citations

* Latency for each stage

* A unique `trace_id`, returned with the answer

### 4. Eval suite in CI

Build at least 25 eval questions with expected source documents. Include permission-trap questions, where the correct result is a refusal, and questions the documents cannot answer.

**Measure:**

| Metric | What it checks | 
| ----- | ----- | 
| **Recall@K and MRR** | The right document is retrieved | 
| **Answer correctness** | The answer contains the expected fact | 
| **Citation accuracy** | Cited documents are the expected ones | 
| **Faithfulness** | Every claim is supported by the cited text | 
| **Permission leak rate** | Restricted content appears in a retrieval, prompt, answer or citation (must be 0) | 
| **Latency** | p50 and p95, end to end and per stage | 

Add a GitHub Actions workflow that runs the suite on every pull request. The build must fail when any metric drops below its threshold or when a single leak is detected.

## Output Format

Every call to the engine returns JSON in this shape.

**A grounded answer:**

```
{
  "question": "What is the daily meal limit when travelling?",
  "user_role": "employee",
  "answer": "Employees can claim up to $75 per day for meals [1].",
  "citations": [
    {
      "ref": 1,
      "doc_id": "hr_travel_policy",
      "title": "Travel and Expense Policy",
      "chunk_id": "hr_travel_policy:4",
      "excerpt": "..."
    }
  ],
  "grounded": true,
  "trace_id": "tr_8f3a21"
}

```

**A refusal, for a question the role may not see or the documents cannot answer:**

```
{
  "question": "What was Q3 revenue?",
  "user_role": "intern",
  "answer": "I don't have enough information to answer that.",
  "citations": [],
  "grounded": false,
  "trace_id": "tr_c07d19"
}

```

> **Note:** A refusal must not reveal that a restricted document exists.

## Submission guidelines

Submit five deliverables.

1. **Complete RAG implementation**
   `rag_pipeline.py`, `qa_engine.py`, the `evals/` folder, and a GitHub Actions workflow that runs the evals. A README must explain how to ingest the documents and ask a question.

2. **Dataset**

   * At least 30 documents across at least 4 departments (for example finance, HR, engineering, legal), with access rules for each

   * Documents of different types and sensitivity levels, including some that only finance or executives may read

   * At least 25 eval questions: answerable questions for different roles, permission traps, and questions the documents cannot answer

3. **Jupyter notebook**
   Experiments and analysis, covering at least:

   * Structure-aware chunking compared with fixed-size chunking

   * Semantic-only, keyword-only and hybrid search compared on recall@K

   * One failure you found in your own evals and how you fixed it

4. **Performance metrics**
   A table of results for retrieval accuracy (recall@K, MRR), answer correctness, citation accuracy, faithfulness, permission leak rate and latency (p50 and p95).

5. **Demo video (3–4 minutes)**
   Show these four things:

   * The same question answered differently for an intern and for a finance manager

   * A cited answer, with its trace

   * A change that breaks quality, caught and failed by CI

   * Your metrics table