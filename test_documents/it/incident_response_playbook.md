# IT Incident Response Playbook

**Department:** It
**Sensitivity:** Confidential
**Allowed Roles:** it, engineering, exec
**Generated:** 2026-12-11

---

IT Incident Response Playbook

Version: 2.3 | Last Updated: September 2024
Classification: CONFIDENTIAL

Incident Types & Severity

SEV-1 (Critical) - All hands, 15 min response
- Complete service outage (customer-facing)
- Data breach or loss
- Security compromise (production)
- Revenue impact > $10K/hour

SEV-2 (Major) - Team response, 1 hour response
- Partial service degradation
- Non-critical system outage
- Security event (non-production)
- Revenue impact $1K-$10K/hour

SEV-3 (Minor) - On-call response, 4 hour response
- Single feature degradation
- Internal tool outage
- Performance degradation
- No revenue impact

SEV-4 (Low) - Next business day
- Cosmetic issues
- Documentation errors
- Enhancement requests

Response Process

1. Detection
- Alert sources: Datadog, PagerDuty, customer reports, statuspage.io
- Auto-ticket creation in Jira (IT-INC prefix)
- Slack notification to #incidents channel

2. Triage (First 15 min)
- Incident Commander (IC) assigned (on-call SRE)
- Severity assessment
- Stakeholder notification (per severity)
- War room: Zoom + Slack thread

3. Investigation
- IC coordinates, delegates
- Runbooks referenced (see below)
- Hypothesis-driven debugging
- Status updates: 15 min (SEV-1), 30 min (SEV-2), 1 hour (SEV-3)

4. Mitigation
- Implement workaround/fix
- Validate with synthetic checks
- Gradual rollout if deployment needed
- Monitor for regression

5. Resolution
- Confirm fix with stakeholders
- Close incident ticket
- Schedule post-mortem (SEV-1/2 within 5 days)

6. Post-Mortem
- Blameless, timeline-focused
- Root cause (5 Whys)
- Action items with owners, due dates
- Share widely (internal blog)

Runbooks (Key Systems)

Auth Service Outage
1. Check Kong upstream health
2. Verify PostgreSQL (Aurora) connectivity
3. Check Redis cluster status
4. Review recent deployments
5. Rollback if deployment-related
6. Failover to DR region if needed

Database Performance
1. Check pg_stat_activity for blocking queries
2. Review slow query log
3. Check connection pool (PgBouncer)
4. Scale read replicas if read-heavy
5. Emergency: Kill long-running queries

Kafka Consumer Lag
1. Check consumer group lag (datadog)
2. Verify consumer pod health
3. Check for poison pill messages
4. Restart consumer pods
5. Increase partition count if persistent

CDN/Origin Issues
1. Check CloudFlare analytics
2. Verify origin health (ALB targets)
3. Check WAF rules blocking traffic
4. Purge cache if stale content
5. Failover to secondary origin

Kubernetes Cluster Issues
1. Check node status (kubectl get nodes)
2. Check system pods (coredns, kube-proxy, aws-node)
3. Check resource pressure (CPU, memory, disk)
4. Check CNI (cilium) health
5. Drain/cordon problematic nodes

Communication Templates

SEV-1 Internal (Slack #incidents)
@channel SEV-1: [Service] - [Brief description]
IC: @name | War room: [Zoom link]
Impact: [Customer-facing description]
Next update: [Time]

Customer Status Page
Title: [Service] Degradation
Status: Investigating / Identified / Monitoring / Resolved
Message: We're aware of an issue affecting [feature]. Our team is investigating. 
Next update in [time].

Executive Brief (Email)
Subject: SEV-1 Incident - [Service] - [Date]
- What happened (2 sentences)
- Customer impact (quantified)
- Current status
- ETA for resolution
- Next update time

Escalation Contacts
- SRE On-call: PagerDuty (IT-SRE)
- IT Security On-call: PagerDuty (IT-SEC)
- Platform Lead: @platform-lead
- VP Engineering: @vp-eng
- CTO: @cto
- CISO: @ciso
- Legal (if data/security): @general-counsel

Tools & Access
- Runbook repo: github.com/companay/runbooks
- Dashboards: Datadog (IT-Incidents)
- War room: zoom.com/j/incident-warroom
- Status page: status.companay.com
- Post-mortem template: Confluence (IT/Post-mortems)