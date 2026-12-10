# Backup and Disaster Recovery Plan

**Department:** It
**Sensitivity:** Confidential
**Allowed Roles:** it, engineering, exec
**Generated:** 2026-12-11

---

Backup and Disaster Recovery Plan

Version: 3.1 | Last Updated: October 2024
Classification: CONFIDENTIAL

Recovery Objectives

| System Tier | RPO | RTO | Backup Frequency |
|-------------|-----|-----|------------------|
| Tier 0 (Revenue-critical) | 0 min | 15 min | Continuous replication |
| Tier 1 (Customer-facing) | 5 min | 1 hour | Every 5 min + snapshots |
| Tier 2 (Internal critical) | 1 hour | 4 hours | Hourly + daily |
| Tier 3 (Standard) | 24 hours | 24 hours | Daily |
| Tier 4 (Archival) | 7 days | 7 days | Weekly |

Tier Classification

Tier 0: Billing DB, Auth DB, User DB, Kafka
Tier 1: Project DB, File metadata, Search indices, Redis
Tier 2: Analytics (Snowflake), Logs, Metrics, Traces
Tier 3: Documentation, Backups, CI artifacts
Tier 4: Audit logs, Compliance archives

Backup Strategy

PostgreSQL (Aurora)
- Continuous: Point-in-time recovery (PITR) to 5 min
- Snapshots: Daily at 02:00 UTC, retained 30 days
- Cross-region: us-west-2, daily copy
- Export: Weekly to S3 (Parquet), retained 1 year
- Test: Monthly restore to staging

Redis (ElastiCache)
- AOF: Every 1 second (fsync always)
- Snapshots: Every 6 hours
- Cross-region: Global Datastore (us-west-2)
- Test: Quarterly failover drill

Kafka (Confluent Cloud)
- Replication factor: 3 (multi-AZ)
- Retention: 7 days (hot), 90 days (cold/S3)
- MirrorMaker: Active-active to us-west-2
- Schema Registry: Backed up daily

OpenSearch (Elastic Cloud)
- Snapshots: Daily at 03:00 UTC to S3
- Retention: 14 days hot, 1 year cold
- Cross-region: Manual snapshot copy monthly
- Test: Quarterly index restore

S3 (Primary Storage)
- Versioning: Enabled on all buckets
- Replication: CRR to us-west-2 (all buckets)
- Lifecycle: IA after 30d, Glacier after 90d, Deep Archive after 365d
- Legal hold: Compliance mode on audit buckets

Kubernetes (EKS)
- etcd: AWS managed, PITR 24 hours
- Config: GitOps (ArgoCD) - Git is source of truth
- PV: EBS snapshots daily, cross-region
- Cluster: Blue-green clusters for DR

Secrets (Vault)
- Primary: Integrated storage (Raft), 3 nodes
- DR: Performance replication to us-west-2
- Snapshots: Daily automated, manual before changes
- Unseal: Shamir (5 shares, 3 threshold), distributed

Disaster Recovery Procedures

Scenario 1: Single AZ Failure (Tier 0/1)
- Automatic: Aurora/Redis/ElastiCache failover
- Manual: Kafka consumer rebalance, K8s pod reschedule
- ETA: < 5 minutes (Tier 0), < 15 minutes (Tier 1)
- Validation: Synthetic checks, health endpoints

Scenario 2: Region Failure (us-east-1)
- Trigger: IC declares region failover
- DNS: Route 53 failover (TTL 60s)
- Data: Promote us-west-2 replicas
- Compute: Scale EKS in us-west-2 (capacity reserved)
- ETA: < 1 hour (Tier 0), < 4 hours (Tier 1)
- Validation: Full smoke test suite

Scenario 3: Data Corruption / Ransomware
- Detect: Anomaly alerts, integrity checks
- Isolate: Network segment, revoke credentials
- Recover: PITR to pre-incident timestamp
- Verify: Checksums, application validation
- ETA: 2-24 hours depending on scope

Scenario 4: Complete Account Compromise
- Trigger: Root credentials compromised
- Action: AWS Support emergency contact
- Recover: New account, restore from cross-account backups
- ETA: 24-72 hours

Testing Schedule

Monthly
- PostgreSQL PITR restore to staging
- Redis failover test (staging)
- S3 cross-region replication verification

Quarterly
- Full region failover drill (staging environment)
- Kafka mirror promotion test
- Vault DR replication failover
- Runbook execution drill (all SEV-1 runbooks)

Annually
- Full production DR test (scheduled maintenance window)
- Third-party penetration test of backup infrastructure
- Recovery time measurement and reporting
- Compliance audit (SOC2, ISO 27001)

Key Contacts
- DR Coordinator: @it-dr-coordinator
- AWS Enterprise Support: 1-800-AWS-SUPPORT (Case: Critical)
- Confluent Support: Enterprise portal
- Elastic Support: Enterprise portal
- Legal (if data breach): @general-counsel

Document Location
- Primary: Confluence (IT/DR-Plan)
- Backup: GitHub (companay/runbooks/dr-plan.md)
- Offline: Printed in IT office safe