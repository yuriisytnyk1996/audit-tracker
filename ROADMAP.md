# Roadmap

Goal: become a fullstack developer (Spring Boot, PostgreSQL, Astro) who works with AI SDLC and security.
Pace: 5-7 hours a week, about 26 weeks. Week numbers are estimates; a stage ends when its "Done when" is met.

**Current stage: 1**

## The app: audit workspace

One place to run a security audit from scope to report.

Audit -> scope (what may be tested) -> checklist (OWASP ASVS) -> evidence and findings -> report

- **First version (stages 1-4):** audits, scope, checklist, findings, evidence files, Semgrep import, print-ready report, login and roles
- **Later:** AI help with report writing, more scanners
- **Not planned:** running scanners from the app, client logins, billing

Weekly rhythm: 4 h building, 1 h security lab, 1 h review with Claude and explaining the code back.

## Before starting
- [ ] Free disk space (23 GB left on 2026-12-21)
- [ ] Choose a Java editor (IntelliJ IDEA recommended)
- [ ] Ask the team: which stack do audited projects use, and which audits come first (web, cloud, mobile, code review)? The answer may reorder stages 4-6
- [ ] Ask the team: what takes the most time in an audit today, and is there a sample report or template (with no client data)?

## Stage 0: Setup (week 1)
- [x] Generate the API with Spring Initializr
- [x] Run PostgreSQL with Docker Compose
- [x] `GET /api/health` returns 200
- [x] First commit

**Done when:** the app starts, connects to the database, and is in git.

## Stage 1: Java and first API (weeks 2-5)
- [ ] Java: records, enums, collections, streams, Optional, exceptions
- [ ] Spring: controllers, services, dependency injection
- [ ] CRUD for audits and their scope items, in memory
- [ ] CRUD for findings, in memory
- [ ] Audit status rules: draft, active, reporting, closed; a closed audit cannot be edited
- [ ] Validation and error handling
- [ ] Tests for every endpoint
- [ ] Lab: access control (PortSwigger)

**Done when:** endpoints have tests, and I can explain dependency injection without notes.

## Stage 2: Database (weeks 6-10)
- [ ] Draw the data model: audit, scope item, requirement, checklist item, finding, evidence
- [ ] SQL by hand: tables, joins, constraints, indexes, transactions, `EXPLAIN ANALYZE`
- [ ] Flyway migrations
- [ ] JPA, the N+1 problem, pagination
- [ ] Load OWASP ASVS requirements from the official file, recording their version
- [ ] Creating an audit also creates its checklist, in one transaction
- [ ] Link findings to checklist items (many-to-many)
- [ ] Semgrep importer with deduplication
- [ ] Lab: SQL injection

**Done when:** Testcontainers tests prove that a failed audit creation leaves nothing behind, and importing the same report twice creates no duplicates.

## Stage 3: Astro UI and report (weeks 11-14)
- [ ] Audit list and audit page with progress
- [ ] Checklist: pass / fail / not applicable / not checked, with notes
- [ ] Findings: filters, severity, triage, comments
- [ ] Evidence upload: screenshots and text files, with size and type limits
- [ ] Semgrep report upload
- [ ] Print-ready HTML report: scope, summary, findings, evidence, fixes (save as PDF from the browser)
- [ ] Lab: XSS

**Done when:** a small audit can go from scope to a saved PDF entirely in the browser.

## Stage 4: Application security (weeks 15-19)
- [ ] One-page threat model (this app stores a list of other systems' weaknesses)
- [ ] Login with Spring Security (session cookie)
- [ ] Roles: lead, auditor, viewer
- [ ] Access checks per audit, including evidence downloads
- [ ] CSRF protection, safe file serving, audit log
- [ ] Attack the app and fix what breaks
- [ ] Labs: authentication, CSRF, file upload; WebGoat

**Done when:** tests prove a user cannot read another audit's findings or evidence.

## Stage 5: AI SDLC (weeks 20-23)
- [ ] CI: tests, Semgrep, Trivy, Gitleaks
- [ ] Feature 1 through the full loop: spec, AI plan, AI code, tests, AI review, human review, CI. Trivy importer
- [ ] Feature 2 through the full loop: Gitleaks importer (reports made with `--redact`)
- [ ] Study prompt injection (findings and evidence are untrusted input to the model)
- [ ] Feature 3 through the full loop: AI drafts a finding's description and fix; a human edits and approves
- [ ] Notes on what AI got wrong

**Done when:** three features have shipped this way, with notes.

## Stage 6: Practice audit (weeks 24-26)
- [ ] Choose OWASP Juice Shop or WebGoat and write the scope in the app
- [ ] Choose a short ASVS subset and work through the checklist
- [ ] Scan, check manually, attach evidence
- [ ] Generate the report from the app
- [ ] Demonstrate to the team and collect feedback

**Done when:** the team has seen the app and a complete report made with it.
