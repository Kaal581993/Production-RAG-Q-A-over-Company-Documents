# IT Security Policy

**Department:** It
**Sensitivity:** Internal
**Allowed Roles:** it, engineering, exec, employee
**Generated:** 2026-12-11

---

IT Security Policy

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

Policy Owner: CISO | Review: Annual | Approval: CEO