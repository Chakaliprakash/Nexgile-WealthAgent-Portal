# Nexgile-WealthAgent Wealth Management Portal
## Functional Requirements (Condensed)

> Single 2-page functional overview (no timelines, no security standards)

---

## 1. Purpose & Outcomes
Provide individual clients, retirement-plan sponsors and participants, and advisory teams with one secure digital experience for portfolios, planning, tax optimization, fiduciary oversight, communication, and reporting.

---

## 2. Primary Users & Role-Based Views
- **Individuals and families:** high-net-worth clients, retirees, business owners, beneficiaries, philanthropic families, and users navigating major life transitions
- **Institutional:** retirement-plan sponsors, HR/benefits teams, CFOs, investment committees, participants, fiduciaries, and plan administrators
- **Internal:** financial advisors, investment teams, tax specialists, estate attorneys, trust officers, compliance, client service, operations, and leadership

---

## 3. Functional Scope (Modules & Key Capabilities)

### A) Individual Wealth Dashboard
- Aggregate taxable, retirement, trust, education, banking, credit, mortgage, and external accounts into real-time portfolio and net-worth views
- Holdings, cost basis, gains/losses, income, allocation, sector/geography, concentration, risk, ESG, benchmarks, and performance attribution across selectable periods
- Goal tracking for retirement, education, purchases, legacy, and life events with funding status, linked accounts, milestones, priorities, forecasts, and scenario comparison
- Secure document vault, AI categorization, versions, expiry/retention, family/advisor sharing, requests, mobile scanning, e-signature, and collaborative review

### B) Tax, Estate & Philanthropy
- Daily tax-loss harvesting with thresholds, wash-sale monitoring, replacement securities, tax impact, approvals, notifications, carryforwards, and annual summaries
- Asset location, capital-gains budgets, lot selection, Roth conversions, RMDs, municipal income, charitable securities, gift exclusions, tax projections, and CPA sharing
- Estate dashboard for wills/trusts/POAs, beneficiaries, tax exposure, gifting, review reminders, family tree, trust assets/distributions, requests, approvals, and fiduciary logs
- DAFs, foundations, charitable trusts, QCDs, giving plans, vehicle comparisons, deduction impact, grants, mission tracking, and family collaboration

### C) Institutional Retirement Plans
- Sponsor dashboard for plan assets, participation, deferrals, match, vesting, loans/hardships, engagement, beneficiaries, auto-enrollment/escalation, and plan health
- 3(38) fiduciary oversight for lineup performance, IPS compliance, fund alerts, quarterly reviews, committee agendas/minutes, action logs, and liability evidence
- Compliance center for Form 5500, ADP/ACP/top-heavy/limits, amendments, notices, audits, DOL/IRS correspondence, deadlines, and corrective actions
- Plan costs, per-participant fees, benchmarks, revenue sharing, disclosures, RFP/vendor scorecards, SLAs, issues, and negotiation opportunities

### D) Participant Portal & Education
- Account, contributions, match, vesting, allocation, performance, projected income, catch-up eligibility, Roth/traditional split, loans, and beneficiaries
- Fund lineup, factsheets, fees, ratings, risk/return, diversification, target-date guidance, rebalancing, contribution changes, loans, hardships, and distributions
- Retirement readiness, income replacement, Social Security, healthcare, deferral/catch-up impacts, retirement-age scenarios, gap analysis, and recommended actions
- Personalized learning paths, assessments, videos, webinars, Q&A, guides, glossary, challenges, completion tracking, and outreach campaigns

### E) Portfolio Tools & Advisor Workstation
- Risk/tolerance and liquidity assessment, strategic/tactical allocation, efficient frontier, correlations, stress tests, Monte Carlo, alternatives, and ESG screening
- Threshold/calendar and tax-aware rebalancing, trade previews, capital-gains budgets, harvesting coordination, cash/distribution sourcing, and execution status
- Advisor client-360, household relationships, tasks, meeting prep/notes, service calendar, workflows, batch actions, segmentation, pipeline, profitability, and compliance reviews
- Attribution and client-branded reports with configurable templates, benchmarks, holdings, gains/income, fees/tax drag, scheduling, engagement tracking, and white labeling

---

## 4. Mobile, Communication & Client Experience
- Native iOS/Android and responsive web access with biometric sign-in, real-time portfolio/goal views, document scanning, offline-safe views, and push notifications
- Secure advisor/team messaging, attachments, video-meeting scheduling/launch, screen/document review, action items, availability, emergency contacts, and communication history
- Client/family/beneficiary permissions, shared plans and vaults, trust distribution requests, educational content, events, personalized alerts, and preference controls
- Service dashboards for advisor response, open requests, meeting cadence, report engagement, portal adoption, satisfaction, and proactive client opportunities

---

## 5. Integrations & Data Sources (Functional)
- Custodians, broker/dealers, banks and account aggregation, market/pricing/reference data, performance/accounting, trading, rebalancing, and alternative-investment platforms
- CRM, financial planning, tax preparation, estate/trust administration, document/e-signature, video, email/SMS/push, calendar, identity, and compliance archiving
- Retirement recordkeepers, payroll, participant census, fund data/Morningstar, Form 5500/testing, plan documents, banking/payment, and regulatory feeds

---

## 6. Core Data Objects (Portal Vocabulary)

| Domain / Group | Core Entities |
|---|---|
| **Client & Accounts** | `Client`, `Household`, `Advisor Team`, `Account`, `Custodian`, `Holding`, `Tax Lot`, `Transaction` |
| **Portfolio & Planning** | `Portfolio`, `Allocation`, `Benchmark`, `Performance`, `Goal`, `Scenario`, `Assumption`, `Recommendation` |
| **Tax & Estate** | `Tax Opportunity`, `Harvest`, `Wash-Sale Window`, `RMD`, `Gift`, `Charity`, `DAF`, `Estate Plan` |
| **Trust & Collaboration** | `Trust`, `Beneficiary`, `Distribution Request`, `Document`, `Message`, `Meeting`, `Action Item` |
| **Retirement Plans** | `Plan`, `Sponsor`, `Participant`, `Contribution`, `Investment Option`, `Fee`, `Test`, `Filing` |
| **Operations & Governance** | `Trade`, `Rebalance`, `Report`, `Alert`, `Approval`, `Compliance Review`, `Audit Event` |

---

## 7. Key Functional Requirements
1. **Role- & relationship-based access** across households, accounts, family members, beneficiaries, sponsors, participants, advisor teams, trust roles, and compliance users
2. **Data freshness and lineage** for balances, holdings, prices, transactions, tax lots, performance, plan records, calculations, imports, corrections, and provider status
3. **Calculation transparency:** Financial calculations must disclose as-of date, assumptions, methods, fees/taxes, uncertainty, limitations, and advisor-reviewed status; scenarios never alter books of record
4. **Global search & saved views** across clients, households, accounts, holdings, goals, plans, documents, messages, tasks, reports, trades, and compliance records
5. **Notifications** for market/portfolio thresholds, goal changes, tax actions, RMDs, documents, meetings, plan deadlines, fund reviews, transactions, and service requests
6. **Approval and audit workflows** for trades, rebalancing, harvesting, distributions, account changes, beneficiary updates, plan actions, and compliance attestations
7. **Bulk/reporting operations** for advisor reviews, rebalancing proposals, communications, plan notices, participant campaigns, report generation, and secure exports
8. **Exception-safe integrations** with duplicate prevention, stale-data indicators, reconciliation, provider outage handling, manual review queues, and traceable corrections
