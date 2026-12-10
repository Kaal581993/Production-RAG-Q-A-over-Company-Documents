# Data Processing Addendum (DPA)

**Department:** Legal
**Sensitivity:** Confidential
**Allowed Roles:** legal, exec, finance
**Generated:** 2026-12-11

---

Data Processing Addendum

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
Processor: _________________ Date: _______