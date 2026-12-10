#!/usr/bin/env python3
"""Generate dummy documents for testing the RAG pipeline."""

import os
from datetime import datetime
from fpdf import FPDF
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from openpyxl import Workbook
from openpyxl.styles import Font, Alignment, PatternFill

# Base directory
BASE_DIR = "/home/kaal/Desktop/Projects/companay-doc-production-rag/test_documents"

# Department configurations
DEPARTMENTS = {
    "finance": {
        "path": os.path.join(BASE_DIR, "finance"),
        "sensitivity": ["internal", "confidential", "restricted"],
        "roles": ["finance", "exec", "cfo"]
    },
    "hr": {
        "path": os.path.join(BASE_DIR, "hr"),
        "sensitivity": ["public", "internal", "confidential"],
        "roles": ["hr", "employee", "manager", "exec"]
    },
    "engineering": {
        "path": os.path.join(BASE_DIR, "engineering"),
        "sensitivity": ["public", "internal", "confidential"],
        "roles": ["engineering", "employee", "exec"]
    },
    "legal": {
        "path": os.path.join(BASE_DIR, "legal"),
        "sensitivity": ["confidential", "restricted"],
        "roles": ["legal", "exec", "cfo"]
    },
    "it": {
        "path": os.path.join(BASE_DIR, "it"),
        "sensitivity": ["internal", "confidential"],
        "roles": ["it", "engineering", "exec"]
    }
}

# Document templates
DOCUMENTS = [
    # Finance documents
    {
        "dept": "finance",
        "filename": "q3_financial_report",
        "title": "Q3 2024 Financial Report",
        "sensitivity": "restricted",
        "roles": ["finance", "exec", "cfo"],
        "content": """Q3 2024 Financial Report

Executive Summary
The company achieved record revenue of $45.2M in Q3 2024, representing a 23% year-over-year growth. 
Operating margins improved to 34% from 29% in Q3 2023.

Revenue Breakdown
- Subscription Revenue: $32.1M (71%)
- Professional Services: $8.5M (19%)
- License Revenue: $4.6M (10%)

Key Metrics
- ARR: $165M (+28% YoY)
- NRR: 118%
- Gross Margin: 78%
- CAC Payback: 14 months

Department Performance
Finance team reduced close cycle from 10 days to 6 days through automation.
New ERP implementation completed on schedule and under budget.

Restricted Information
Q4 guidance projects revenue of $48-50M. 
Executive compensation pool increased to $4.2M.
Pending acquisition of DataFlow Inc. valued at $120M.
Board approved share buyback program of $25M."""
    },
    {
        "dept": "finance",
        "filename": "travel_expense_policy",
        "title": "Travel and Expense Policy",
        "sensitivity": "internal",
        "roles": ["finance", "employee", "manager"],
        "content": """Travel and Expense Policy

Version: 2.1 | Effective: January 1, 2024

Purpose
This policy establishes guidelines for business travel expenses and reimbursement procedures.

Meals and Incidentals
- Daily meal allowance: $75 per day (domestic), $100 per day (international)
- Breakfast: $15 | Lunch: $25 | Dinner: $35 (domestic)
- Incidentals: $15 per day

Transportation
- Air travel: Economy class for flights under 6 hours, Business class for 6+ hours
- Ground transport: Ride-sharing, taxi, or public transit
- Mileage reimbursement: $0.67 per mile (IRS 2024 rate)

Lodging
- Maximum $250/night (domestic), $350/night (international)
- Exceptions require VP approval

Approval Process
- Under $500: Manager approval
- $500-$2,000: Director approval
- Over $2,000: VP Finance approval

Non-Reimbursable Expenses
- Personal entertainment
- Alcohol (unless part of client dinner with prior approval)
- Spouse/partner travel costs
- Fines or penalties"""
    },
    {
        "dept": "finance",
        "filename": "budget_planning_2025",
        "title": "2025 Budget Planning Guidelines",
        "sensitivity": "confidential",
        "roles": ["finance", "exec", "cfo"],
        "content": """2025 Budget Planning Guidelines

Overview
Fiscal year 2025 budget planning begins October 1, 2024. All departments must submit 
preliminary budgets by November 15, 2024.

Revenue Targets
- Target ARR: $220M (+33% YoY)
- New logo acquisition: $45M ARR
- Expansion revenue: $25M ARR

Department Allocations (Preliminary)
- Engineering: $42M (35% of OpEx)
- Sales & Marketing: $38M (32% of OpEx)
- G&A: $18M (15% of OpEx)
- Customer Success: $12M (10% of OpEx)
- Finance: $8M (7% of OpEx)
- HR: $6M (5% of OpEx)

Headcount Planning
- Net new hires: 85 FTEs
- Engineering: 40
- Sales: 25
- Customer Success: 10
- G&A: 10

Capital Expenditures
- Data center expansion: $5M
- Security infrastructure: $2M
- Office renovation (HQ): $3M

Risk Factors
- Economic uncertainty may impact enterprise sales cycles
- Cloud infrastructure costs projected to increase 15%
- Competitive pressure on pricing"""
    },
    {
        "dept": "finance",
        "filename": "vendor_contracts_summary",
        "title": "Vendor Contracts Summary 2024",
        "sensitivity": "confidential",
        "roles": ["finance", "exec", "legal"],
        "content": """Vendor Contracts Summary 2024

Top 10 Vendors by Annual Spend

1. Amazon Web Services - $2.4M/year
   Contract: 3-year enterprise agreement (expires Dec 2026)
   Services: EC2, RDS, S3, CloudFront, Lambda

2. Snowflake - $480K/year
   Contract: 2-year commitment (expires Mar 2025)
   Services: Data warehouse, Snowpark

3. Datadog - $320K/year
   Contract: Annual renewal (expires Jun 2025)
   Services: APM, logs, infrastructure monitoring

4. Salesforce - $280K/year
   Contract: 3-year (expires Sep 2026)
   Services: Sales Cloud, Service Cloud, Marketing Cloud

5. GitHub Enterprise - $180K/year
   Contract: Annual (expires Jan 2025)
   Services: GitHub Advanced Security, Copilot

6. Atlassian - $150K/year
   Contract: 2-year (expires Aug 2025)
   Services: Jira, Confluence, Bitbucket

7. Okta - $120K/year
   Contract: 3-year (expires Oct 2026)
   Services: SSO, MFA, lifecycle management

8. Zendesk - $95K/year
   Contract: Annual (expires Apr 2025)
   Services: Support, Guide, Explore

9. Segment - $85K/year
   Contract: 2-year (expires Jul 2025)
   Services: Customer data platform

10. Cloudflare - $75K/year
    Contract: Annual (expires Feb 2025)
    Services: WAF, CDN, DDoS protection

Total Annual Vendor Spend: $4.285M
Renewals Due in Q1 2025: GitHub, Snowflake, Atlassian, Zendesk, Cloudflare"""
    },
    {
        "dept": "finance",
        "filename": "payroll_summary_q3",
        "title": "Q3 2024 Payroll Summary",
        "sensitivity": "restricted",
        "roles": ["finance", "cfo", "hr"],
        "content": """Q3 2024 Payroll Summary

Total Payroll: $8.7M (July-September)

Breakdown by Department
- Engineering: $4.2M (185 employees)
- Sales & Marketing: $2.1M (65 employees)
- Customer Success: $890K (35 employees)
- G&A: $780K (28 employees)
- Finance: $420K (12 employees)
- HR: $310K (8 employees)

Executive Compensation (Restricted)
- CEO: $450K base + $1.2M equity
- CFO: $320K base + $680K equity
- CTO: $350K base + $850K equity
- VP Sales: $280K base + $550K equity
- VP Engineering: $290K base + $600K equity

Bonus Pool: $2.1M (distributed per performance ratings)
Equity Grants: 450K shares (vesting over 4 years)

Benefits Cost: $1.4M (health, 401k match, wellness)

Year-to-Date Total: $25.8M
Budget Variance: -2.3% (under budget)"""
    },
    
    # HR Documents
    {
        "dept": "hr",
        "filename": "employee_handbook",
        "title": "Employee Handbook 2024",
        "sensitivity": "public",
        "roles": ["employee", "manager", "hr", "exec"],
        "content": """Employee Handbook 2024

Welcome to Companay!

Mission & Values
We build technology that empowers teams to collaborate seamlessly.
Our values: Customer First, Iterate Fast, Own Outcomes, Be Kind.

Employment Policies
- At-will employment (where applicable)
- Equal opportunity employer
- Anti-harassment and discrimination policy
- Remote work policy: Hybrid (3 days office, 2 days remote)

Work Hours & Time Off
- Standard hours: 9am-5pm local time, Monday-Friday
- Flexible scheduling available with manager approval
- 15 days PTO annually (pro-rated for partial years)
- 10 company holidays
- 5 sick days
- Parental leave: 16 weeks paid (primary), 6 weeks (secondary)

Benefits
- Health: Medical, dental, vision (100% employee, 80% dependents)
- 401k: 4% company match
- Wellness stipend: $500/year
- Learning budget: $2,000/year
- Equipment: New laptop every 3 years

Performance & Growth
- Semi-annual performance reviews
- Career ladder framework published internally
- Promotion cycles: February and August
- Internal mobility encouraged

Code of Conduct
- Professional communication
- Data protection and confidentiality
- Security awareness training (annual)
- Incident reporting procedures"""
    },
    {
        "dept": "hr",
        "filename": "hiring_policy",
        "title": "Hiring and Recruitment Policy",
        "sensitivity": "internal",
        "roles": ["hr", "manager", "exec"],
        "content": """Hiring and Recruitment Policy

Version: 3.0 | Effective: March 1, 2024

Recruitment Process
1. Hiring manager submits requisition via Workday
2. HR reviews and approves (3 business days)
3. Job posted internally (5 business days) then externally
4. Recruiter screens candidates
5. Hiring team interviews (max 4 rounds)
6. Decision and offer within 3 days of final interview

Interview Guidelines
- Structured interviews with scorecards
- Minimum 2 interviewers per round
- No questions about protected characteristics
- Take-home assignments: max 3 hours, paid $150

Offer Process
- HR prepares offer with compensation band
- VP approval required for offers above band
- Equity grants require CFO approval
- Background check for all full-time roles

Diversity & Inclusion
- Diverse slate requirement: at least 2 underrepresented candidates in final round
- Bias awareness training for all interviewers
- Annual diversity hiring report to board

Referral Program
- Employee referral bonus: $3,000 (paid after 90 days)
- Referral candidates prioritized for phone screen
- No limit on referrals per employee

Contractor Conversion
- 6-month minimum tenure
- Performance rating of "meets" or above
- Budget approval required"""
    },
    {
        "dept": "hr",
        "filename": "compensation_bands",
        "title": "2024 Compensation Bands",
        "sensitivity": "confidential",
        "roles": ["hr", "exec", "finance", "manager"],
        "content": """2024 Compensation Bands (USD, Annual Base)

Engineering
- IC1 (Junior): $90K - $120K
- IC2 (Mid): $120K - $160K
- IC3 (Senior): $160K - $210K
- IC4 (Staff): $210K - $270K
- IC5 (Principal): $270K - $340K
- M1 (Engineering Manager): $190K - $250K
- M2 (Director): $250K - $320K
- M3 (VP): $320K - $420K

Sales
- SDR: $60K - $80K base + $40K - $60K variable
- AE (SMB): $80K - $110K base + $80K - $120K variable
- AE (Enterprise): $110K - $150K base + $120K - $200K variable
- Sales Manager: $130K - $170K base + $100K - $150K variable
- Sales Director: $170K - $220K base + $150K - $250K variable
- VP Sales: $220K - $300K base + $250K - $400K variable

Customer Success
- CSM: $75K - $100K base + $25K - $40K variable
- Senior CSM: $100K - $130K base + $30K - $50K variable
- CS Manager: $120K - $160K base + $40K - $70K variable
- Director CS: $160K - $210K base + $70K - $100K variable

G&A (Finance, HR, Legal, IT)
- Analyst/Coordinator: $65K - $85K
- Specialist: $85K - $115K
- Senior Specialist: $115K - $150K
- Manager: $140K - $185K
- Director: $185K - $240K
- VP: $240K - $320K

Equity Guidelines (Annual Refresh)
- IC1-IC2: 5K - 15K shares
- IC3-IC4: 15K - 40K shares
- IC5/M1: 40K - 80K shares
- M2: 80K - 150K shares
- M3: 150K - 300K shares

Geographic Differentials
- SF Bay Area: Base
- NYC: +10%
- Seattle: +5%
- Austin: -5%
- Remote (other): -10%"""
    },
    {
        "dept": "hr",
        "filename": "performance_review_guide",
        "title": "Performance Review Guide 2024",
        "sensitivity": "internal",
        "roles": ["hr", "manager", "employee", "exec"],
        "content": """Performance Review Guide 2024

Review Cycle
- H1 Review: January 15 - February 28 (covers July-December)
- H2 Review: July 15 - August 31 (covers January-June)

Rating Scale
5 - Exceptional: Consistently exceeds expectations, significant impact
4 - Exceeds: Frequently exceeds expectations, strong impact
3 - Meets: Consistently meets expectations, solid contributor
2 - Below: Occasionally meets expectations, needs improvement
1 - Unsatisfactory: Rarely meets expectations, immediate action needed

Review Components
1. Self-Assessment (employee completes)
2. Manager Assessment
3. Peer Feedback (3-5 colleagues)
4. Upward Feedback (for managers)
5. Calibration Meeting (managers + HR)

Calibration Guidelines
- Target distribution: 10% Exceptional, 20% Exceeds, 50% Meets, 15% Below, 5% Unsatisfactory
- No forced ranking within teams < 10 people
- Calibration led by HR Business Partner

Promotion Criteria
- IC2→IC3: Sustained "Exceeds" for 2+ cycles, scope expansion
- IC3→IC4: "Exceptional" in current scope, drives team-level impact
- IC4→IC5: Organization-level impact, technical strategy
- Management track: People development, delivery excellence

Compensation Impact
- Exceptional: 8-12% merit + 1.5x equity refresh
- Exceeds: 5-8% merit + 1.25x equity refresh
- Meets: 3-5% merit + 1.0x equity refresh
- Below: 0-2% merit + 0.5x equity refresh
- Unsatisfactory: 0% merit, PIP required

Timeline
- Jan 15: Self-assessments open
- Feb 1: Self-assessments due
- Feb 15: Manager assessments due
- Feb 20: Peer feedback due
- Feb 25: Calibration meetings
- Feb 28: Final ratings locked
- Mar 15: Compensation letters issued"""
    },
    {
        "dept": "hr",
        "filename": "leave_policy",
        "title": "Leave of Absence Policy",
        "sensitivity": "internal",
        "roles": ["hr", "employee", "manager"],
        "content": """Leave of Absence Policy

Types of Leave

1. Paid Time Off (PTO)
   - Accrual: 1.25 days/month (15 days/year)
   - Carryover: Maximum 5 days to next year
   - Payout: Unused PTO paid on termination

2. Sick Leave
   - 5 days/year, no carryover
   - Doctor's note required after 3 consecutive days
   - Can be used for mental health

3. Parental Leave
   - Primary caregiver: 16 weeks at 100% pay
   - Secondary caregiver: 6 weeks at 100% pay
   - Adoption/foster: Same as birth
   - Job protection: 12 months

4. Medical Leave (FMLA/CFRA)
   - 12 weeks job-protected leave
   - First 6 weeks at 60% pay (SDI), then unpaid
   - Benefits continue during leave
   - Certification required

5. Bereavement Leave
   - Immediate family: 5 days paid
   - Extended family: 3 days paid
   - Additional unpaid time available

6. Jury Duty / Witness Leave
   - Paid for duration of service
   - Jury fees remitted to company

7. Military Leave
   - Up to 30 days paid per year
   - USERRA protections apply

8. Sabbatical Leave
   - Eligibility: 7 years continuous service
   - Duration: 4 weeks paid
   - One-time benefit
   - Requires 6-month notice

Request Process
- PTO: 2 weeks notice preferred, manager approval
- Medical/Parental: HR initiates, 30 days notice when possible
- Other: Submit via Workday, HR reviews within 3 days

Return to Work
- Medical clearance required for medical leave > 2 weeks
- Phased return available (up to 4 weeks)
- Accommodations per ADA/interactive process"""
    },
    
    # Engineering Documents
    {
        "dept": "engineering",
        "filename": "architecture_overview",
        "title": "System Architecture Overview",
        "sensitivity": "internal",
        "roles": ["engineering", "employee", "exec"],
        "content": """System Architecture Overview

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
- SLIs/SLOs defined for all critical paths"""
    },
    {
        "dept": "engineering",
        "filename": "api_documentation",
        "title": "REST API Documentation v2",
        "sensitivity": "public",
        "roles": ["engineering", "employee", "exec"],
        "content": """REST API Documentation v2

Base URL: https://api.companay.com/v2
Authentication: Bearer token (OAuth 2.0)

Rate Limits
- Authenticated: 1,000 req/min
- Anonymous: 100 req/min
- Burst: 2x limit for 10 seconds

Common Headers
- Authorization: Bearer <token>
- Content-Type: application/json
- Accept: application/json
- Idempotency-Key: <uuid> (for POST/PUT/PATCH)

Error Format
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Description of error",
    "details": [{"field": "email", "issue": "invalid format"}]
  }
}

Core Endpoints

Authentication
POST   /auth/token           - Exchange credentials for access token
POST   /auth/refresh         - Refresh access token
POST   /auth/revoke          - Revoke token
GET    /auth/userinfo        - Get current user info

Users
GET    /users                - List users (paginated)
POST   /users                - Create user
GET    /users/{id}           - Get user
PATCH  /users/{id}           - Update user
DELETE /users/{id}           - Delete user
GET    /users/{id}/projects  - User's projects

Projects
GET    /projects             - List projects (filter: status, owner, member)
POST   /projects             - Create project
GET    /projects/{id}        - Get project
PATCH  /projects/{id}        - Update project
DELETE /projects/{id}        - Delete project
GET    /projects/{id}/tasks  - Project tasks
POST   /projects/{id}/members - Add member
DELETE /projects/{id}/members/{userId} - Remove member

Tasks
GET    /tasks                - List tasks (filter: project, assignee, status)
POST   /tasks                - Create task
GET    /tasks/{id}           - Get task
PATCH  /tasks/{id}           - Update task
DELETE /tasks/{id}           - Delete task
POST   /tasks/{id}/comments  - Add comment
GET    /tasks/{id}/comments  - List comments

Files
POST   /files/upload         - Initiate upload (returns presigned URL)
POST   /files/complete       - Complete multipart upload
GET    /files/{id}           - Get file metadata
GET    /files/{id}/download  - Get download URL
DELETE /files/{id}           - Delete file

Search
GET    /search               - Global search (q, type, filters)
POST   /search/semantic      - Semantic search (vector)

Webhooks
POST   /webhooks             - Register webhook
GET    /webhooks             - List webhooks
DELETE /webhooks/{id}        - Delete webhook
GET    /webhooks/{id}/deliveries - Delivery history

Pagination
- Query params: page, per_page (max 100)
- Response includes: data, pagination {page, per_page, total, total_pages}

Versioning
- URL path versioning (/v2/)
- Deprecation notice: 6 months
- Sunset header on deprecated endpoints"""
    },
    {
        "dept": "engineering",
        "filename": "security_incident_response",
        "title": "Security Incident Response Plan",
        "sensitivity": "confidential",
        "roles": ["engineering", "it", "exec", "legal"],
        "content": """Security Incident Response Plan

Version: 2.1 | Last Updated: September 2024
Classification: CONFIDENTIAL

Incident Classification

P0 - Critical (Response: 15 min)
- Active data breach or exfiltration
- Production system compromise
- Ransomware attack
- Customer PII exposure

P1 - High (Response: 1 hour)
- Vulnerability actively exploited
- Unauthorized access to internal systems
- Service degradation with security impact
- Credential compromise

P2 - Medium (Response: 4 hours)
- Suspicious activity requiring investigation
- Vulnerability with known exploit (no evidence of exploitation)
- Policy violation with security implications
- Phishing campaign targeting employees

P3 - Low (Response: 24 hours)
- Security scan findings
- Policy violation (minor)
- Security awareness issues
- Vulnerability without known exploit

Response Team Roles

Incident Commander (IC)
- Overall authority and decision making
- Communication with executives
- Resource allocation
- Current: VP Engineering / CTO (on-call rotation)

Security Lead
- Technical investigation lead
- Forensics coordination
- Threat intelligence
- Current: Security Engineering Manager

Communications Lead
- Internal stakeholder updates
- Customer communication (if needed)
- Legal/PR coordination
- Current: Director of Communications

Engineering Lead
- Service impact assessment
- Mitigation implementation
- System recovery
- Current: On-call Engineering Manager

Legal/Compliance Lead
- Regulatory notification requirements
- Evidence preservation
- Law enforcement coordination
- Current: General Counsel

Response Phases

1. Detection & Analysis (0-1 hour)
   - Alert triage and classification
   - Initial evidence collection
   - Impact assessment
   - Team assembly

2. Containment (1-4 hours)
   - Short-term: Network isolation, account disable
   - Long-term: Patch, config changes, rebuild
   - Evidence preservation

3. Eradication (4-24 hours)
   - Root cause identification
   - Malware removal
   - Vulnerability patching
   - Credential rotation

4. Recovery (24-72 hours)
   - System restoration from clean backups
   - Monitoring enhancement
   - Gradual traffic restoration
   - Validation testing

5. Post-Incident (within 1 week)
   - Root cause analysis (RCA)
   - Action items with owners and deadlines
   - Documentation and knowledge sharing
   - Process improvements

Communication Protocols

Internal
- P0/P1: #incident-response Slack channel + PagerDuty
- Status updates every 30 min (P0) / 1 hour (P1)
- Executive brief at 1 hour (P0) / 4 hours (P1)

External
- Customer notification: Within 24 hours if data affected
- Regulatory: Per GDPR (72 hrs), CCPA, industry requirements
- Law enforcement: As advised by Legal
- Public statement: Approved by CEO + Legal

Escalation Contacts
- VP Engineering: +1-XXX-XXX-XXXX
- CTO: +1-XXX-XXX-XXXX
- General Counsel: +1-XXX-XXX-XXXX
- CISO (external): +1-XXX-XXX-XXXX
- Cyber insurance: +1-XXX-XXX-XXXX (Policy: CYB-2024-045678)"""
    },
    {
        "dept": "engineering",
        "filename": "deployment_runbook",
        "title": "Production Deployment Runbook",
        "sensitivity": "internal",
        "roles": ["engineering", "it", "exec"],
        "content": """Production Deployment Runbook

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
- CTO: @cto"""
    },
    {
        "dept": "engineering",
        "filename": "tech_debt_register",
        "title": "Technical Debt Register Q4 2024",
        "sensitivity": "internal",
        "roles": ["engineering", "exec"],
        "content": """Technical Debt Register Q4 2024

Priority: P0 (Critical) - Address Immediately

1. Auth Service: Session store migration
   - Issue: Redis cluster at 90% capacity, single AZ
   - Risk: Session loss during AZ failure
   - Effort: 3 weeks | Owner: Platform Team
   - Target: Complete by Nov 15

2. Billing Service: Float precision errors
   - Issue: JavaScript float math causing penny discrepancies
   - Risk: Invoice inaccuracies, compliance issues
   - Effort: 1 week | Owner: Payments Team
   - Target: Complete by Oct 31

3. File Service: Virus scanner timeout
   - Issue: ClamAV times out on files > 500MB
   - Risk: Malware bypass, upload failures
   - Effort: 2 weeks | Owner: Platform Team
   - Target: Complete by Nov 30

Priority: P1 (High) - Next Quarter

4. Search Service: Elasticsearch 7.x EOL
   - Issue: ES 7.17 reaches EOL Feb 2025
   - Risk: No security patches, compliance gap
   - Effort: 6 weeks | Owner: Search Team
   - Target: Complete by Jan 31, 2025

5. API Gateway: Kong 2.x deprecated
   - Issue: Kong 2.8 no longer supported
   - Risk: Plugin incompatibility, security
   - Effort: 4 weeks | Owner: Platform Team
   - Target: Complete by Dec 31

6. User Service: Monolithic schema
   - Issue: 200+ column users table, slow migrations
   - Risk: Deployment risk, performance
   - Effort: 8 weeks | Owner: Core Team
   - Target: Complete by Mar 31, 2025

Priority: P2 (Medium) - Ongoing

7. CI/CD: Flaky test suite (15% failure rate)
   - Issue: Integration tests non-deterministic
   - Risk: Deployment delays, lost confidence
   - Effort: Ongoing | Owner: All Teams

8. Observability: Missing SLOs for 12 services
   - Issue: No error budget tracking
   - Risk: Invisible degradation
   - Effort: 2 weeks | Owner: SRE Team

9. Database: Connection pooling exhaustion
   - Issue: PgBouncer config not tuned for peak
   - Risk: Connection errors under load
   - Effort: 1 week | Owner: Platform Team

10. Documentation: API docs 40% outdated
    - Issue: OpenAPI spec drift
    - Risk: Integration failures, support burden
    - Effort: Ongoing | Owner: All Teams

Resolved This Quarter
✓ Migration from self-hosted GitLab to GitHub Enterprise
✓ Kubernetes 1.27 → 1.28 upgrade
✓ PostgreSQL 14 → 16 upgrade
✓ Terraform 1.5 → 1.9 upgrade
✓ Vault 1.13 → 1.16 upgrade"""
    },
    {
        "dept": "engineering",
        "filename": "ai_ml_model_card",
        "title": "AI/ML Model Card - Text Embedding v3",
        "sensitivity": "internal",
        "roles": ["engineering", "exec"],
        "content": """AI/ML Model Card - Text Embedding v3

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
- On-call: @ml-oncall (PagerDuty)"""
    },
    
    # Legal Documents
    {
        "dept": "legal",
        "filename": "terms_of_service",
        "title": "Terms of Service",
        "sensitivity": "public",
        "roles": ["legal", "employee", "exec"],
        "content": """Terms of Service

Effective Date: January 1, 2024
Last Updated: October 15, 2024

1. Acceptance of Terms
By accessing or using Companay services ("Service"), you agree to be bound by these Terms of Service ("Terms"). If you disagree with any part, you may not use the Service.

2. Description of Service
Companay provides a collaborative workspace platform including project management, document sharing, team communication, and AI-powered productivity features.

3. User Accounts
- You must be 13+ years old (16+ in EU)
- Provide accurate registration information
- Maintain password security
- Notify us of unauthorized access
- One account per person

4. Subscription & Billing
- Plans: Free, Pro ($12/user/mo), Business ($24/user/mo), Enterprise (custom)
- Billed monthly or annually (annual: 20% discount)
- Auto-renewal unless cancelled 30 days prior
- Price changes: 30 days notice
- Refunds: Prorated for annual plans cancelled mid-term

5. User Content
- You retain ownership of your content
- Grant us license to host, process, display for Service
- You are responsible for your content
- We may remove content violating these Terms

6. Acceptable Use
You will not:
- Violate laws or regulations
- Infringe intellectual property
- Transmit malware or harmful code
- Impersonate others
- Scrape or harvest data
- Reverse engineer the Service
- Use for competitive analysis

7. Intellectual Property
- Service and all IP rights remain ours
- No license granted except as stated
- "Companay" and logos are trademarks
- Feedback granted royalty-free license

8. Privacy
Your data is processed per our Privacy Policy. By using the Service, you consent to data processing described therein.

9. Disclaimers
SERVICE PROVIDED "AS IS" WITHOUT WARRANTIES OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING MERCHANTABILITY, FITNESS FOR PURPOSE, NON-INFRINGEMENT.

10. Limitation of Liability
TO THE MAXIMUM EXTENT PERMITTED BY LAW, WE ARE NOT LIABLE FOR INDIRECT, INCIDENTAL, SPECIAL, CONSEQUENTIAL, OR PUNITIVE DAMAGES, OR LOSS OF PROFITS, DATA, OR BUSINESS. TOTAL LIABILITY LIMITED TO FEES PAID IN PRIOR 12 MONTHS.

11. Indemnification
You agree to defend and hold us harmless from claims arising from your use, content, or violation of these Terms.

12. Termination
We may suspend or terminate for material breach. You may cancel anytime. Surviving provisions: 5, 7, 9, 10, 11, 13, 14.

13. Governing Law
California law, exclusive jurisdiction in San Francisco County courts.

14. Changes
We may modify Terms with 30 days notice. Continued use constitutes acceptance.

Contact: legal@companay.com"""
    },
    {
        "dept": "legal",
        "filename": "privacy_policy",
        "title": "Privacy Policy",
        "sensitivity": "public",
        "roles": ["legal", "employee", "exec"],
        "content": """Privacy Policy

Effective Date: January 1, 2024
Last Updated: October 15, 2024

1. Information We Collect

Account Information
- Name, email, password hash, profile picture
- Company name, role, department
- Phone number (optional, for 2FA)

Usage Data
- IP address, browser type, OS, device IDs
- Login timestamps, feature usage, API calls
- Search queries, clickstream, session duration

Content Data
- Files, messages, comments, tasks you create
- Metadata: timestamps, collaborators, versions
- AI-generated content (embeddings, summaries)

Third-Party Data
- OAuth providers (Google, Microsoft, GitHub, Slack)
- Payment processors (Stripe)
- Analytics (Segment, Amplitude)
- Support (Zendesk)

2. How We Use Information

Service Delivery
- Provide, maintain, improve the Service
- Authenticate users, enforce permissions
- Process payments, send notifications

Analytics & Improvement
- Usage analytics, feature adoption
- Performance monitoring, debugging
- A/B testing, product research

Communication
- Transactional emails (security, billing)
- Marketing (with consent, opt-out available)
- Support responses

Legal & Safety
- Comply with legal obligations
- Prevent fraud, abuse, security incidents
- Enforce Terms of Service

3. Data Sharing

Service Providers
- AWS (hosting), Stripe (payments), SendGrid (email)
- Segment (analytics), Zendesk (support)
- All under DPAs with SCCs

Legal Requirements
- Law enforcement with valid process
- Regulatory investigations
- Protect rights/safety

Business Transfers
- Merger, acquisition, asset sale
- Notice provided, choice to delete

4. Data Retention
- Account data: Until deletion + 30 days
- Usage logs: 13 months
- Backups: 90 days (encrypted)
- Legal holds: Until released

5. Your Rights (GDPR/CCPA)
- Access, rectification, erasure
- Restriction, portability, objection
- Withdraw consent
- Lodge complaint with supervisory authority

6. Security
- Encryption at rest (AES-256) and in transit (TLS 1.3)
- SOC2 Type II, annual penetration testing
- Bug bounty program
- Incident notification per law

7. International Transfers
- SCCs for EU/UK data
- Adequacy decisions where available
- US data hosted in US regions

8. Children's Privacy
- Not directed to under 13 (16 in EU)
- Parental consent required
- Contact us if discovered

9. California Privacy Rights
- Shine the Light: No third-party sharing for marketing
- Do Not Sell: We don't sell personal information
- Metrics: Requests received/fulfilled in annual report

10. Changes
- Material changes: 30 days notice via email/banner
- Archive of previous versions available

Contact: privacy@companay.com | DPO: dpo@companay.com"""
    },
    {
        "dept": "legal",
        "filename": "data_processing_addendum",
        "title": "Data Processing Addendum (DPA)",
        "sensitivity": "confidential",
        "roles": ["legal", "exec", "finance"],
        "content": """Data Processing Addendum

Version: 2.0 | Effective: January 1, 2024

Parties
- Controller: Customer ("Data Controller")
- Processor: Companay, Inc. ("Data Processor")

1. Scope and Definitions
This DPA applies to Personal Data processed by Processor on behalf of Controller 
in connection with the Agreement. Terms follow GDPR Art. 4 definitions.

Personal Data Categories:
- Employee/contractor contact info
- Authentication credentials (hashed)
- Usage analytics, logs
- Support communications
- File content and metadata

Special Categories: None intentionally processed.

Data Subjects: Controller's employees, contractors, end users.

2. Processor Obligations

Processing Instructions
- Process only per documented Controller instructions
- No independent processing purpose
- Notify Controller if instruction violates law

Confidentiality
- Personnel bound by confidentiality agreements
- Annual privacy training required
- Access on need-to-know basis

Security Measures (Art. 32)
- Encryption: AES-256 at rest, TLS 1.3 in transit
- Access control: RBAC, MFA, least privilege
- Monitoring: SIEM, IDS, vulnerability scanning
- Incident response: 72-hour breach notification
- Certifications: SOC2 Type II, ISO 27001

Subprocessors
- Prior written authorization required
- Current authorized subprocessors:
  * AWS (hosting) - US, EU regions
  * Stripe (payments) - US
  * SendGrid (email) - US
  * Segment (analytics) - US, EU
  * Zendesk (support) - US, EU
- Flow-down DPA terms required
- 30-day notice for new subprocessors

3. Data Subject Rights
- Processor assists Controller with DSARs within 10 days
- Technical measures for erasure, portability, restriction
- No independent response to data subjects

4. International Transfers
- SCCs (2021) for all non-adequate transfers
- UK Addendum for UK transfers
- Supplementary measures per Schrems II
- Processor maintains transfer records

5. Breach Notification
- Processor notifies Controller within 24 hours of discovery
- Details: nature, categories, approximate numbers, likely consequences
- Measures taken or proposed
- Cooperation with Controller notifications

6. Audits and Inspections
- Controller may audit annually with 30 days notice
- Processor provides SOC2 report annually
- Remediation of findings within 60 days
- Costs: Controller bears audit costs

7. Deletion and Return
- Delete/return all Personal Data at termination
- Certification of deletion within 30 days
- Backups: deleted per retention schedule (90 days max)

8. Liability
- Per Agreement liability provisions
- Processor liability not limited for DPA breaches

9. Term and Termination
- Survives Agreement termination
- Either party may terminate for material breach (30-day cure)

Governing Law: California | Jurisdiction: San Francisco

Signatures:
Controller: _________________ Date: _______
Processor: _________________ Date: _______"""
    },
    {
        "dept": "legal",
        "filename": "ip_assignment_agreement",
        "title": "Intellectual Property Assignment Agreement",
        "sensitivity": "restricted",
        "roles": ["legal", "exec", "hr"],
        "content": """Intellectual Property Assignment Agreement

This Agreement is entered into between Companay, Inc. ("Company") and the undersigned 
("Employee/Contractor") as a condition of employment/engagement.

1. Assignment of Inventions
Employee assigns to Company all right, title, interest in:
- Inventions, improvements, discoveries, concepts, ideas
- Works of authorship, designs, algorithms, code
- Trade secrets, know-how, methodologies
Created during employment, using Company resources, or relating to Company business.

2. Works Made for Hire
All work product created within scope of employment is "work made for hire" 
under Copyright Act. If not deemed work made for hire, assignment in Section 1 applies.

3. Prior Inventions
Employee discloses on Schedule A all prior inventions not assigned to Company.
Company claims no rights to Schedule A inventions.
Employee agrees not to incorporate Schedule A inventions into Company work without written consent.

4. Moral Rights
Employee waives all moral rights (attribution, integrity) to maximum extent permitted.

5. Cooperation
Employee agrees to:
- Execute all documents for IP protection (patents, copyrights, trademarks)
- Assist in prosecution, enforcement, defense
- Notify Company of potential infringement
- Power of attorney granted for IP matters

6. Confidential Information
Employee acknowledges access to trade secrets and confidential information including:
- Customer lists, pricing, financials
- Technical architecture, algorithms, roadmaps
- Business strategies, M&A activity
- Employee compensation, performance data

7. Non-Compete (Where Enforceable)
For 12 months post-employment, Employee will not:
- Compete with Company in SaaS collaboration market
- Solicit Company customers or employees
- Use Company confidential information
Geographic scope: Worldwide (remote-first company)

8. Non-Solicitation (12 months)
- No solicitation of Company customers
- No solicitation of Company employees
- No hiring of Company employees

9. Remedies
- Irreparable harm presumed for breach
- Injunctive relief available without bond
- Attorneys' fees to prevailing party
- Liquidated damages: $50,000 per breach (where permitted)

10. General
- Governing law: California
- Severability: Invalid provisions severed
- Entire agreement: Supersedes prior agreements
- Amendments: Written, signed by both parties

Employee Signature: _________________ Date: _______
Print Name: _________________________
Title: ______________________________

Company Signature: _________________ Date: _______
Print Name: _________________________
Title: ______________________________

Schedule A - Prior Inventions
[Attach separate sheet if needed]
1. ___________________________________
2. ___________________________________
3. ___________________________________"""
    },
    {
        "dept": "legal",
        "filename": "vendor_msa_template",
        "title": "Master Services Agreement Template",
        "sensitivity": "confidential",
        "roles": ["legal", "exec", "finance"],
        "content": """Master Services Agreement Template

Version: 1.5 | For Internal Use Only

This Master Services Agreement ("MSA") is entered into between Companay, Inc. ("Company") 
and [VENDOR NAME] ("Vendor") effective [DATE].

1. Services
Vendor shall perform Services described in Statements of Work ("SOWs") referencing this MSA.
Each SOW specifies: scope, deliverables, timeline, fees, acceptance criteria.

2. Term and Termination
- Initial term: Per SOW
- Renewal: Automatic unless 30 days written notice
- Termination for convenience: 30 days notice (Company), 60 days (Vendor)
- Termination for cause: 15 days cure period
- Effect: Pay for completed work, return materials

3. Fees and Payment
- Per SOW (fixed fee, T&M, or milestone)
- Net 30 payment terms
- Invoices: Detailed, monthly
- Expenses: Pre-approved, receipts required
- Taxes: Vendor responsible for all taxes
- Setoff: Company may offset amounts owed

4. Intellectual Property
- Work Product: Company owns all deliverables, IP rights
- Vendor Background IP: Vendor retains, grants perpetual license
- Third-party IP: Vendor warrants rights, indemnifies
- Open Source: Disclose, comply with licenses
- Patents: Vendor assigns inventions made during Services

5. Confidentiality
- Mutual NDA terms apply (5 years post-termination)
- Exceptions: Public knowledge, independent development, legal requirement
- Data protection: Per DPA (attached)
- Return/destroy on termination

6. Warranties
- Professional skill and care
- Conform to SOW specifications
- Non-infringement
- No viruses/malicious code
- Compliance with laws

7. Indemnification
- Vendor indemnifies: IP infringement, breach, negligence, employment claims
- Company indemnifies: Company IP, breach
- Procedure: Prompt notice, control of defense, cooperation
- Cap: 2x fees paid in prior 12 months (except IP, confidentiality)

8. Insurance
- Commercial General Liability: $2M
- Professional Liability (E&O): $2M
- Cyber Liability: $2M
- Workers' Comp: Statutory
- Company as additional insured
- 30-day cancellation notice

9. Limitation of Liability
- No consequential, indirect, punitive damages
- Cap: 2x fees (except: IP, confidentiality, fraud, willful misconduct)
- No cap for: Data breaches caused by Vendor negligence

10. Compliance
- Anti-corruption (FCPA, UK Bribery Act)
- Export controls, sanctions
- Labor laws, modern slavery
- ESG reporting (if >$1M annual)

11. General
- Governing law: California
- Jurisdiction: San Francisco
- Force majeure: Excused performance
- Assignment: Company may assign; Vendor needs consent
- Notices: Email + certified mail
- Entire agreement: MSA + SOWs + DPA

Exhibits:
A - Data Processing Addendum
B - Security Requirements
C - Insurance Requirements
D - SOW Template

Company: _________________ Date: _______
Vendor: _________________ Date: _______"""
    },
    {
        "dept": "legal",
        "filename": "litigation_hold_notice",
        "title": "Litigation Hold Notice - Confidential",
        "sensitivity": "restricted",
        "roles": ["legal", "exec"],
        "content": """LITIGATION HOLD NOTICE - CONFIDENTIAL - ATTORNEY-CLIENT PRIVILEGED

TO: All Department Heads, IT, Records Management
FROM: General Counsel
DATE: October 20, 2024
RE: Preservation Obligation - Matter No. 2024-CV-045678

PRIVILEGED AND CONFIDENTIAL - DO NOT FORWARD WITHOUT LEGAL APPROVAL

1. Matter Overview
Companay has received a preservation demand in connection with potential litigation 
involving [REDACTED - PATENT INFRINGEMENT CLAIM]. The matter alleges infringement 
of U.S. Patent No. [REDACTED] related to our real-time collaboration features.

2. Preservation Scope
You must immediately preserve and prevent the deletion, modification, or destruction of:
- ALL documents (electronic and physical) relating to:
  * Real-time collaboration architecture (2020-present)
  * Operational transformation / CRDT implementation
  * WebSocket infrastructure and message routing
  * Competitive analysis of [REDACTED COMPETITOR]
  * Patent landscape reviews for collaboration technology
  * Communications with [REDACTED] regarding partnerships/acquisition
- ALL communications (email, Slack, Teams, text, verbal notes) on these topics
- ALL source code, design docs, architecture diagrams, meeting notes
- ALL version control history (Git), CI/CD logs, deployment records

3. Custodians (Initial List)
- VP Engineering, CTO
- Principal Engineers: [REDACTED NAMES]
- Engineering Managers: Collaboration, Real-time, Platform teams
- Product Managers: Collaboration features
- Patent Counsel, Outside Counsel
- Any employee who worked on real-time features 2020-present

4. Data Sources to Preserve
- Email (Gmail/Outlook) - including archives, deleted items
- Slack - all channels, DMs, shared files
- GitHub - repos, issues, PRs, wikis, Actions logs
- Confluence/Jira - spaces, tickets, comments
- Google Drive/SharePoint - all files
- Zoom/Teams recordings and transcripts
- Local hard drives, personal devices used for work
- Backup systems (do not expire/rotate)

5. Immediate Actions Required
□ Acknowledge receipt within 2 hours
□ Suspend auto-deletion/retention policies for relevant data
□ Notify custodians in your department (template attached)
□ Preserve existing backups, halt rotation
□ Document preservation steps taken
□ Report compliance to Legal by October 27, 2024

6. Ongoing Obligations
- Preservation continues until Legal releases hold
- New relevant materials must be preserved
- Quarterly compliance certification required
- Violations: disciplinary action up to termination, court sanctions

7. Questions and Escalation
Legal Hold Admin: legal-hold@companay.com
Outside Counsel: [REDACTED]
Emergency: General Counsel direct line

ACKNOWLEDGMENT OF RECEIPT
I have read and understand this Litigation Hold Notice.

Name: _________________ Signature: _________________ Date: _______
Department: _________________ Title: _________________

THIS DOCUMENT IS PROTECTED BY ATTORNEY-CLIENT PRIVILEGE AND WORK PRODUCT DOCTRINE."""
    },
    
    # IT Documents
    {
        "dept": "it",
        "filename": "it_security_policy",
        "title": "IT Security Policy",
        "sensitivity": "internal",
        "roles": ["it", "engineering", "exec", "employee"],
        "content": """IT Security Policy

Version: 4.0 | Effective: January 1, 2024
Classification: INTERNAL

1. Purpose
Establish security requirements for all IT systems, data, and personnel.

2. Scope
Applies to: All employees, contractors, third parties accessing Company systems.

3. Access Control

Identity Management
- Okta SSO for all applications
- MFA required (TOTP, WebAuthn, Okta Verify)
- Provisioning: Day 1 access via HR trigger
- Deprovisioning: Immediate on termination, 24hr on role change
- Access reviews: Quarterly (managers), Semi-annual (auditors)

Privileged Access
- PAM solution (CyberArk) for infrastructure
- Just-in-time access, max 4 hours
- Session recording and keystroke logging
- Break-glass procedure for emergencies
- Annual recertification

Network Access
- Zero Trust: No implicit trust, verify every request
- Device compliance required (CrowdStrike)
- Network segmentation: Prod, Staging, Corp, Guest
- VPN only for legacy systems (deprecating)

4. Endpoint Security

Managed Devices
- MDM enrollment required (Jamf/Microsoft Intune)
- Disk encryption: FileVault/BitLocker
- Auto-lock: 15 min inactivity
- Remote wipe capability
- OS updates: 14-day deferral max
- EDR: CrowdStrike Falcon

BYOD (Limited)
- Email/calendar only via Outlook mobile
- No data download to personal devices
- Containerized apps for approved use cases
- Annual re-attestation

5. Data Protection

Classification
- Public: Marketing, public docs
- Internal: Default for all company data
- Confidential: Customer data, financials, strategy
- Restricted: PII, secrets, keys, litigation

Handling
- Encryption at rest (AES-256) and transit (TLS 1.3)
- DLP: Email, cloud storage, endpoint
- Data retention: Per records schedule
- Disposal: Certified destruction

6. Vulnerability Management

Scanning
- SAST/DAST: Every PR (GitHub Advanced Security)
- Container: Trivy on every build
- Infrastructure: Weekly (Tenable)
- Penetration test: Annual (external), Quarterly (internal)

Patching
- Critical: 72 hours (CVSS >= 9.0)
- High: 14 days (CVSS 7.0-8.9)
- Medium: 60 days (CVSS 4.0-6.9)
- Low: Next maintenance window

7. Incident Response
- Per Security Incident Response Plan (Engineering)
- IT Security on-call: @it-security-oncall
- Evidence preservation chain of custody
- Law enforcement coordination via Legal

8. Training and Awareness
- Annual security training (KnowBe4)
- Phishing simulations: Monthly
- Role-based training: Developers (secure coding), Finance (BEC), IT (advanced)
- New hire: Within 30 days

9. Vendor Security
- Security questionnaire for all vendors
- SOC2 Type II required for data processors
- Right to audit in contracts
- Continuous monitoring (SecurityScorecard)

10. Compliance
- SOC2 Type II (annual)
- ISO 27001 (certified)
- GDPR, CCPA compliance
- PCI DSS SAQ-A (payment pages)

Policy Owner: CISO | Review: Annual | Approval: CEO"""
    },
    {
        "dept": "it",
        "filename": "software_asset_inventory",
        "title": "Software Asset Inventory 2024",
        "sensitivity": "internal",
        "roles": ["it", "finance", "exec"],
        "content": """Software Asset Inventory 2024

Generated: October 2024 | Next Review: January 2025

SaaS Applications (127 total)

Productivity & Collaboration
- Google Workspace Business Plus: 450 licenses, $81,000/yr
- Slack Business+: 450 licenses, $67,500/yr
- Zoom One Business: 200 licenses, $39,600/yr
- Notion Enterprise: 150 licenses, $30,000/yr
- Miro Enterprise: 100 licenses, $19,200/yr
- Figma Professional: 50 licenses, $14,400/yr

Engineering & Development
- GitHub Enterprise Cloud: 200 seats, $43,200/yr
- GitHub Copilot Business: 180 seats, $38,880/yr
- GitHub Advanced Security: Included
- Datadog Pro: 500 hosts, $320,000/yr
- Sentry Business: 200 seats, $48,000/yr
- CircleCI: 100 containers, $36,000/yr
- SonarCloud: 50 projects, $12,000/yr
- Snyk Enterprise: 200 developers, $60,000/yr

Sales & Marketing
- Salesforce Enterprise: 65 licenses, $124,800/yr
- HubSpot Marketing Hub: Professional, $18,000/yr
- Outreach.io: 25 seats, $30,000/yr
- LinkedIn Sales Navigator: 20 seats, $19,200/yr
- Gong.io: 30 seats, $45,000/yr
- Chili Piper: 15 seats, $9,000/yr

Customer Success & Support
- Zendesk Suite: 25 agents, $37,500/yr
- Gainsight CS: 15 seats, $45,000/yr
- Intercom: 5000 MAU, $24,000/yr
- Pendo.io: 10K MAU, $36,000/yr

Finance & HR
- Workday HCM: 450 employees, $135,000/yr
- Workday Financials: Included
- NetSuite: 10 users, $48,000/yr
- Ramp: 450 cards, $0 (revenue share)
- TravelPerk: 450 users, $18,000/yr
- Greenhouse: 20 seats, $24,000/yr
- Lattice: 450 employees, $27,000/yr

Security & IT
- Okta Workforce Identity: 450 users, $54,000/yr
- 1Password Business: 450 users, $35,640/yr
- CrowdStrike Falcon: 450 endpoints, $67,500/yr
- Jamf Pro: 450 devices, $32,400/yr
- Tenable.io: 500 assets, $24,000/yr
- PagerDuty: 15 users, $18,000/yr
- Statuspage: 1 plan, $3,600/yr

Infrastructure & Cloud
- AWS: $2.4M/yr (EA)
- Snowflake: $480K/yr
- Cloudflare: $75K/yr
- PagerDuty: Included above

On-Premise / Self-Hosted
- HashiCorp Vault Enterprise: 3 clusters, $45,000/yr
- Kong Gateway Enterprise: 10 nodes, $60,000/yr
- Elasticsearch (Elastic Cloud): 5TB, $180,000/yr
- Redis Enterprise: 2TB, $96,000/yr
- PostgreSQL (Aurora): Included in AWS
- Kafka (Confluent Cloud): 100TB/mo, $120,000/yr

Total Annual SaaS Spend: $2,156,720
Total Annual Infrastructure: $3,451,000
Grand Total: $5,607,720

License Compliance
- All subscriptions current
- No true-up risks identified
- 12 applications up for renewal Q1 2025
- Optimization opportunity: ~$180K (unused licenses)"""
    },
    {
        "dept": "it",
        "filename": "incident_response_playbook",
        "title": "IT Incident Response Playbook",
        "sensitivity": "confidential",
        "roles": ["it", "engineering", "exec"],
        "content": """IT Incident Response Playbook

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
- Post-mortem template: Confluence (IT/Post-mortems)"""
    },
    {
        "dept": "it",
        "filename": "backup_recovery_plan",
        "title": "Backup and Disaster Recovery Plan",
        "sensitivity": "confidential",
        "roles": ["it", "engineering", "exec"],
        "content": """Backup and Disaster Recovery Plan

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
- Offline: Printed in IT office safe"""
    },
]

def create_pdf(doc, dept_path):
    """Create a PDF document."""
    pdf = FPDF()
    pdf.add_page()
    pdf.set_margins(15, 15, 15)
    effective_width = pdf.w - pdf.l_margin - pdf.r_margin
    pdf.set_font("Helvetica", "B", 16)
    pdf.cell(effective_width, 10, doc["title"], new_x="LMARGIN", new_y="NEXT", align="C")
    pdf.ln(5)
    pdf.set_font("Helvetica", "", 10)
    pdf.cell(effective_width, 6, f"Department: {doc['dept'].title()}", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(effective_width, 6, f"Sensitivity: {doc['sensitivity'].title()}", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(effective_width, 6, f"Allowed Roles: {', '.join(doc['roles'])}", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(effective_width, 6, f"Generated: {datetime.now().strftime('%Y-%m-%d')}", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(5)
    pdf.set_font("Helvetica", "", 8)
    # Split content into lines and add
    for line in doc["content"].split('\n'):
        # Replace Unicode characters with ASCII equivalents
        line = line.replace('┌', '+').replace('┐', '+').replace('└', '+').replace('┘', '+')
        line = line.replace('├', '+').replace('┤', '+').replace('┬', '+').replace('┴', '+').replace('┼', '+')
        line = line.replace('│', '|').replace('─', '-').replace('▶', '->').replace('→', '->')
        line = line.replace('▼', 'v').replace('▲', '^').replace('●', '*').replace('■', '#')
        line = line.replace('✓', 'OK').replace('✗', 'X').replace('★', '*').replace('☆', '*')
        line = line.replace('◆', '<>').replace('◇', '<>').replace('♦', '<>')
        line = line.replace('•', '-').replace('·', '.').replace('…', '...')
        line = line.replace('◀', '<-').replace('▶', '->').replace('◁', '<').replace('▷', '>')
        # Handle any remaining non-latin1 characters by removing them
        line = ''.join(c if ord(c) < 256 else '?' for c in line)
        # Handle very long lines by truncating or splitting
        if len(line) > 100:
            # Split long lines
            words = line.split(' ')
            current_line = ""
            for word in words:
                if len(current_line) + len(word) + 1 > 90:
                    if current_line:
                        try:
                            pdf.multi_cell(effective_width, 5, current_line)
                        except:
                            pdf.multi_cell(effective_width, 5, current_line[:90])
                    current_line = word
                else:
                    if current_line:
                        current_line += " " + word
                    else:
                        current_line = word
            if current_line:
                try:
                    pdf.multi_cell(effective_width, 5, current_line)
                except:
                    pdf.multi_cell(effective_width, 5, current_line[:90])
        elif line.strip():
            try:
                pdf.multi_cell(effective_width, 5, line)
            except:
                pdf.multi_cell(effective_width, 5, line[:90])
        else:
            pdf.ln(3)
    filepath = os.path.join(dept_path, f"{doc['filename']}.pdf")
    pdf.output(filepath)
    return filepath

def create_docx(doc, dept_path):
    """Create a DOCX document."""
    docx_doc = Document()
    # Title
    title = docx_doc.add_heading(doc["title"], 0)
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    # Metadata
    meta = docx_doc.add_paragraph()
    meta.add_run(f"Department: {doc['dept'].title()}\n").bold = True
    meta.add_run(f"Sensitivity: {doc['sensitivity'].title()}\n")
    meta.add_run(f"Allowed Roles: {', '.join(doc['roles'])}\n")
    meta.add_run(f"Generated: {datetime.now().strftime('%Y-%m-%d')}")
    docx_doc.add_paragraph()  # spacer
    # Content
    for line in doc["content"].split('\n'):
        if line.startswith('# '):
            docx_doc.add_heading(line[2:], 1)
        elif line.startswith('## '):
            docx_doc.add_heading(line[3:], 2)
        elif line.startswith('### '):
            docx_doc.add_heading(line[4:], 3)
        elif line.strip() == '':
            docx_doc.add_paragraph()
        else:
            p = docx_doc.add_paragraph(line)
            p.style = docx_doc.styles['Normal']
    filepath = os.path.join(dept_path, f"{doc['filename']}.docx")
    docx_doc.save(filepath)
    return filepath

def create_xlsx(doc, dept_path):
    """Create an XLSX document."""
    wb = Workbook()
    ws = wb.active
    ws.title = "Document"
    # Headers
    headers = ["Field", "Value"]
    for col, header in enumerate(headers, 1):
        cell = ws.cell(row=1, column=col, value=header)
        cell.font = Font(bold=True)
        cell.fill = PatternFill(start_color="4472C4", end_color="4472C4", fill_type="solid")
        cell.font = Font(bold=True, color="FFFFFF")
    # Metadata rows
    meta_data = [
        ("Title", doc["title"]),
        ("Department", doc["dept"].title()),
        ("Sensitivity", doc["sensitivity"].title()),
        ("Allowed Roles", ", ".join(doc["roles"])),
        ("Generated", datetime.now().strftime('%Y-%m-%d')),
    ]
    for row_idx, (field, value) in enumerate(meta_data, 2):
        ws.cell(row=row_idx, column=1, value=field)
        ws.cell(row=row_idx, column=2, value=value)
    # Content rows
    content_start = len(meta_data) + 2
    ws.cell(row=content_start, column=1, value="Content").font = Font(bold=True)
    for i, line in enumerate(doc["content"].split('\n')):
        ws.cell(row=content_start + 1 + i, column=1, value="")
        ws.cell(row=content_start + 1 + i, column=2, value=line)
    # Adjust column widths
    ws.column_dimensions['A'].width = 25
    ws.column_dimensions['B'].width = 100
    filepath = os.path.join(dept_path, f"{doc['filename']}.xlsx")
    wb.save(filepath)
    return filepath

def create_md(doc, dept_path):
    """Create a Markdown document."""
    lines = [
        f"# {doc['title']}",
        "",
        f"**Department:** {doc['dept'].title()}",
        f"**Sensitivity:** {doc['sensitivity'].title()}",
        f"**Allowed Roles:** {', '.join(doc['roles'])}",
        f"**Generated:** {datetime.now().strftime('%Y-%m-%d')}",
        "",
        "---",
        "",
        doc["content"]
    ]
    filepath = os.path.join(dept_path, f"{doc['filename']}.md")
    with open(filepath, 'w') as f:
        f.write('\n'.join(lines))
    return filepath

def create_txt(doc, dept_path):
    """Create a plain text document."""
    lines = [
        doc['title'],
        "=" * len(doc['title']),
        "",
        f"Department: {doc['dept'].title()}",
        f"Sensitivity: {doc['sensitivity'].title()}",
        f"Allowed Roles: {', '.join(doc['roles'])}",
        f"Generated: {datetime.now().strftime('%Y-%m-%d')}",
        "",
        "-" * 60,
        "",
        doc["content"]
    ]
    filepath = os.path.join(dept_path, f"{doc['filename']}.txt")
    with open(filepath, 'w') as f:
        f.write('\n'.join(lines))
    return filepath

def main():
    print("Generating test documents...")
    created = []
    
    for doc in DOCUMENTS:
        dept = doc["dept"]
        dept_path = DEPARTMENTS[dept]["path"]
        
        # Create all formats
        pdf_path = create_pdf(doc, dept_path)
        docx_path = create_docx(doc, dept_path)
        xlsx_path = create_xlsx(doc, dept_path)
        md_path = create_md(doc, dept_path)
        txt_path = create_txt(doc, dept_path)
        
        created.append({
            "dept": dept,
            "title": doc["title"],
            "files": [pdf_path, docx_path, xlsx_path, md_path, txt_path]
        })
        print(f"  Created: {doc['title']} ({dept})")
    
    print(f"\nTotal documents created: {len(created)}")
    print(f"Total files created: {len(created) * 5}")
    
    # Summary by department
    print("\nBy Department:")
    for dept in DEPARTMENTS:
        count = sum(1 for d in created if d["dept"] == dept)
        print(f"  {dept.title()}: {count} documents ({count * 5} files)")

if __name__ == "__main__":
    main()