# AI/ML Model Card - Text Embedding v3

**Department:** Engineering
**Sensitivity:** Internal
**Allowed Roles:** engineering, exec
**Generated:** 2026-12-11

---

AI/ML Model Card - Text Embedding v3

Model Details
- Name: companay-embed-v3
- Version: 3.2.1
- Type: Dense vector embedding (BERT-base architecture)
- Dimensions: 768
- Max Sequence Length: 512 tokens
- License: Apache 2.0 (internal use)

Training Data
- Internal corpus: 2.4M documents (code, docs, tickets, chats)
- Public datasets: MS MARCO, NQ, HotpotQA, FEVER
- Languages: English (95%), Spanish, French, German, Japanese
- Date range: 2020-2024
- PII: Scrubbed using Presidio + manual review

Performance Metrics
- MTEB Benchmark (English): 62.3 avg
  - Retrieval: 68.1
  - STS: 82.4
  - Classification: 78.9
  - Clustering: 54.2
  - Reranking: 61.8
- Internal eval (RAG): 87% answer correctness @ k=5
- Latency: p50=45ms, p99=120ms (GPU), p50=180ms (CPU)

Intended Use
- Semantic search for internal knowledge base
- RAG retrieval for customer support bot
- Code search for engineering team
- Document classification for legal/finance

Limitations
- Performance degrades on domain-specific jargon (finance, legal)
- Shorter context window vs. newer models (512 vs 8192 tokens)
- Bias: Over-represents engineering terminology
- Not suitable for: Multilingual retrieval, long document QA

Ethical Considerations
- Trained on internal data with employee consent
- No customer data in training
- Fairness testing across departments quarterly
- Opt-out mechanism for employee data

Deployment
- Serving: TensorRT-LLM on T4 GPUs (3 replicas)
- Autoscaling: 3-10 replicas based on queue depth
- A/B testing: 10% traffic to v3.3 (experimental)
- Monitoring: Drift detection (embedding shift > 0.15 cosine)

Maintenance
- Retraining: Quarterly (next: Jan 2025)
- Evaluation: Monthly on golden set (500 queries)
- Versioning: Semantic (MAJOR=arch, MINOR=data, PATCH=hyperparams)
- Rollback: Previous version kept for 90 days

Contact
- Model Owner: ML Platform Team
- Slack: #ml-platform
- On-call: @ml-oncall (PagerDuty)