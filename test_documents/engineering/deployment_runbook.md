# Production Deployment Runbook

**Department:** Engineering
**Sensitivity:** Internal
**Allowed Roles:** engineering, it, exec
**Generated:** 2026-12-11

---

Production Deployment Runbook

Version: 3.5 | Last Updated: October 2024

Deployment Schedule
- Regular deployments: Tuesday & Thursday, 10am-12pm PT
- Hotfixes: Any time with IC approval
- No deployments: Friday, holidays, last week of quarter
- Blackout periods: Board meetings, major customer events

Pre-Deployment Checklist
□ All CI checks pass (build, test, lint, security scan)
□ Staging deployment successful (> 30 min soak)
□ Database migrations reviewed and tested
□ Feature flags configured for gradual rollout
□ Rollback plan documented and tested
□ On-call engineer acknowledged
□ Stakeholders notified (Slack #deployments)
□ Runbook reviewed for service-specific steps

Deployment Process (Blue/Green)

1. Pre-flight (T-30 min)
   - Verify cluster capacity (CPU < 70%, Memory < 75%)
   - Check error budgets (SLO burn rate < 2x)
   - Confirm no active incidents
   - Stage container images to ECR

2. Deploy to Green (T-0)
   - ArgoCD sync to green namespace
   - Run smoke tests against green
   - Verify health endpoints
   - Check custom metrics (latency, error rate)

3. Canary Traffic (T+5 min)
   - Shift 5% traffic to green (Istio VirtualService)
   - Monitor for 10 minutes
   - Key metrics: p99 latency, error rate, business metrics

4. Progressive Rollout (T+15 min)
   - 25% → 50% → 75% → 100% (10 min intervals)
   - Automated rollback if error rate > 1% or p99 > 2x baseline
   - Manual pause/resume available

5. Post-Deployment (T+60 min)
   - Monitor for 30 minutes at 100%
   - Verify business metrics (signups, revenue events)
   - Decommission blue namespace
   - Update deployment record

Rollback Procedure
1. Immediate: Istio route 100% to blue (30 seconds)
2. Verify blue health
3. Investigate green failure
4. Document in incident tracker
5. Schedule post-mortem if customer impact

Service-Specific Notes
- Auth Service: Zero-downtime requires session migration
- Billing Service: Coordinate with Stripe maintenance windows
- Search Service: Reindex takes 4 hours, plan separately
- AI Service: Model version pinned, separate deploy process

Emergency Contacts
- Platform On-call: @platform-oncall (PagerDuty)
- SRE Lead: @sre-lead
- VP Engineering: @vp-eng
- CTO: @cto