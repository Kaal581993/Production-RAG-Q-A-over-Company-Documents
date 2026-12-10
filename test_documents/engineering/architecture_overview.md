# System Architecture Overview

**Department:** Engineering
**Sensitivity:** Internal
**Allowed Roles:** engineering, employee, exec
**Generated:** 2026-12-11

---

System Architecture Overview

Version: 4.2 | Last Updated: October 2024

High-Level Architecture
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   Client    │────▶│  API Gateway │────▶│  Services   │
│  (Web/iOS/  │     │  (Kong)      │     │  (K8s)      │
│  Android)   │     └──────────────┘     └──────┬──────┘
└─────────────┘                                  │
                                                 ▼
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│  Analytics  │◀───│  Event Bus   │◀───│  Services   │
│  (Snowflake)│     │  (Kafka)     │     │  (K8s)      │
└─────────────┘     └──────────────┘     └─────────────┘

Core Services (23 microservices)
- Auth Service: Authentication, authorization, SSO
- User Service: Profile, preferences, notifications
- Project Service: Projects, tasks, comments
- File Service: Upload, storage, CDN, virus scanning
- Search Service: Elasticsearch, semantic search
- Billing Service: Subscriptions, invoices, payments
- Analytics Service: Events, dashboards, exports
- Integration Service: Webhooks, OAuth, marketplace
- AI Service: Embeddings, completions, RAG pipeline

Data Layer
- Primary: PostgreSQL (Aurora) - 15TB
- Cache: Redis Cluster - 2TB
- Search: Elasticsearch - 5TB
- Analytics: Snowflake - 50TB
- Object Storage: S3 - 200TB
- Message Queue: Kafka - 100TB/day

Infrastructure
- Kubernetes: EKS (3 clusters: prod, staging, dev)
- Regions: us-east-1 (primary), us-west-2 (DR)
- CDN: CloudFront (150+ edge locations)
- DNS: Route 53
- IaC: Terraform + Helm

Security
- mTLS between all services (Istio)
- Secrets: Vault + AWS Secrets Manager
- WAF: Cloudflare + AWS WAF
- Scanning: Snyk, Trivy, Semgrep in CI
- Compliance: SOC2 Type II, GDPR, CCPA

Observability
- Metrics: Prometheus + Grafana
- Logs: Loki + Grafana
- Traces: Tempo + Grafana
- Alerting: Alertmanager + PagerDuty
- SLIs/SLOs defined for all critical paths