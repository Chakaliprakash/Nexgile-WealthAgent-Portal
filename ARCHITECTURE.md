# Nexgile-WealthAgent — Enterprise Architecture & Implementation Blueprint

## 1. Architecture Overview
- **Frontend:** React 19 + Vite + CSS3 Design System (Forest Green, Brushed Gold & Warm Ivory tokens, Light & Dark modes, Apple-inspired frosted glass UI, Floating DB-Connected Multi-Agent AI Studio).
- **Backend:** Java 21 + Spring Boot 4.1.0 + Spring JDBC (`JdbcTemplate`) + Spring AI 2.0.0 (`ChatClient` with grounded local fallback) + Domain-driven modular services (`WealthPortalController`, `EnterpriseModulesController`, `CalculationEngineService`, `WealthAgentOrchestratorService`, `AiDatabaseActionService`).
- **Database:** MySQL 9.x (`jdbc:mysql://localhost:3306/nexgile_wealthagent`) with an isolated H2 (`MODE=MySQL`) profile for zero-config local execution and JUnit 5 automated testing.

## 2. Database ER Diagram
```mermaid
erDiagram
    HOUSEHOLDS ||--o{ ACCOUNTS : owns
    HOUSEHOLDS ||--o{ GOALS : tracks
    HOUSEHOLDS ||--o{ TAX_OPPORTUNITIES : identifies
    HOUSEHOLDS ||--o{ VAULT_DOCUMENTS : stores
    HOUSEHOLDS ||--o{ ESTATES_TRUSTS : governs
    HOUSEHOLDS ||--o{ PHILANTHROPY_DAFS : funds
    ACCOUNTS ||--o{ HOLDINGS : contains
    ACCOUNTS ||--o{ TRANSACTIONS : records
    RETIREMENT_PLANS ||--o{ PARTICIPANT_ACCOUNTS : enrolls
    APPROVAL_WORKFLOWS ||--o{ AUDIT_EVENTS : logs
```

## 3. User-Role Access Matrix
| Role | Wealth Dashboard | Tax & Estate | Institutional 401(k) | Participant Portal | Advisor & Analytics | Admin & Audit |
|---|---|---|---|---|---|---|
| Individual Client / Household Owner | Read/Write | Read/Approve | — | — | Read Reports | View Own Audit |
| Beneficiary | Restricted Read | Trust View Only | — | — | — | — |
| Financial / Senior Advisor | Full Read/Write | Full Read/Write | Read | — | Full Workstation | Read Audit |
| Plan Sponsor / Trustee | — | — | Full 3(38) & 5500 | — | — | Approve Plan Actions |
| Retirement Participant | — | — | — | Full Portal | — | — |
| Compliance / Operations / Admin | Read All | Read All | Read All | Read | Full | Full Admin & Flags |

## 4. API Specification Summary
- `GET /api/v1/dashboard` — Aggregated household net worth, accounts, holdings, goals, documents, disclosures
- `GET /api/v1/tax-estate` & `POST /api/v1/tax-estate/{id}/decision` — Tax-loss harvesting & wash-sale decisions
- `GET /api/v1/tax-estate/extended` — Estates, Trusts, Distribution Requests, DAFs, RMD/Roth projections
- `GET /api/v1/retirement` — Institutional 3(38) plans, Form 5500, fee benchmarks, participant account
- `GET /api/v1/advisor/analytics` — Monte Carlo P10/P50/P90, Stress Tests, Rebalance Previews, Client-360 Tasks
- `POST /api/v1/advisor/tasks` & `POST /api/v1/advisor/tasks/{id}/complete` — Advisor Client-360 task management
- `GET /api/v1/reports/export` — Downloadable CSV attribution & holdings report
- `GET /api/v1/notifications` & `POST /api/v1/notifications/{id}/read` — Notifications center
- `GET /api/v1/integrations` & `POST /api/v1/integrations/{id}/toggle` — Sandbox provider adapters
- `POST /api/v1/imports/transactions` — CSV transaction import with validation & duplicate detection
- `GET /api/v1/admin/overview` & `POST /api/v1/admin/flags/{key}/toggle` — Feature flags & system health
- `GET /api/v1/governance` & `POST /api/v1/governance/approvals/{id}/decision` — Approvals & immutable audit trail
- `POST /api/v1/ai/command` & `GET /api/v1/agents/roster` — Direct DB-connected Multi-Agent AI Studio
