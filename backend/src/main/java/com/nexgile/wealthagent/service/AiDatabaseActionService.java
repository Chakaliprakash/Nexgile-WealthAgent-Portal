package com.nexgile.wealthagent.service;

import com.nexgile.wealthagent.model.PortalModels.*;
import com.nexgile.wealthagent.repository.WealthJdbcRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiDatabaseActionService {

    public record AiCommandResult(
            String agentName,
            String reply,
            boolean databaseMutated,
            String sqlActionSummary,
            List<AgentBriefing> updatedAgents,
            List<java.util.Map<String, Object>> chartData
    ) {
        public AiCommandResult(String agentName, String reply, boolean databaseMutated, String sqlActionSummary, List<AgentBriefing> updatedAgents) {
            this(agentName, reply, databaseMutated, sqlActionSummary, updatedAgents, null);
        }
    }

    private final WealthJdbcRepository repository;
    private final WealthAiService aiService;
    private final WealthAgentOrchestratorService orchestratorService;

    public AiDatabaseActionService(
            WealthJdbcRepository repository,
            WealthAiService aiService,
            WealthAgentOrchestratorService orchestratorService
    ) {
        this.repository = repository;
        this.aiService = aiService;
        this.orchestratorService = orchestratorService;
    }

    public AiCommandResult executeCommand(String prompt, String selectedAgent, String roleView) {
        return executeCommand(prompt, "", selectedAgent, roleView);
    }

    public AiCommandResult executeCommand(String prompt, String history, String selectedAgent, String roleView) {
        String raw = prompt == null ? "" : prompt.trim();
        String lower = raw.toLowerCase();
        Household hh = repository.findPrimaryHousehold();

        // Dynamic Pie Chart Response based on what the user asks for!
        if (lower.contains("pie") || lower.contains("chart") || lower.contains("allocation") || lower.contains("breakdown")) {
            String[] palette = {"#1A73E8", "#1E8E3E", "#F9AB00", "#D93025", "#7C3AED", "#0F766E"};
            List<java.util.Map<String, Object>> chartPoints = new java.util.ArrayList<>();
            String chartTitle;
            String sqlSummary;

            if (lower.contains("account") || lower.contains("custodian") || lower.contains("bank") || lower.contains("wealth")) {
                chartTitle = "Accounts Breakdown";
                sqlSummary = "SELECT account_name, balance FROM accounts";
                int idx = 0;
                for (Account a : repository.findAccountsByHousehold(hh.id())) {
                    chartPoints.add(java.util.Map.of("label", a.accountType() + " (" + a.custodian().split(" ")[0] + ")", "value", a.balance(), "color", palette[idx++ % palette.length]));
                }
            } else if (lower.contains("holding") || lower.contains("stock") || lower.contains("ticker") || lower.contains("etf")) {
                chartTitle = "Top Holdings Breakdown";
                sqlSummary = "SELECT ticker, market_value FROM holdings";
                int idx = 0;
                for (Holding h : repository.findHoldingsByHousehold(hh.id())) {
                    chartPoints.add(java.util.Map.of("label", h.ticker(), "value", h.marketValue(), "color", palette[idx++ % palette.length]));
                }
            } else if (lower.contains("goal") || lower.contains("target")) {
                chartTitle = "Financial Goals Target Breakdown";
                sqlSummary = "SELECT title, target_amount FROM goals";
                int idx = 0;
                for (Goal g : repository.findGoalsByHousehold(hh.id())) {
                    chartPoints.add(java.util.Map.of("label", g.category(), "value", g.targetAmount(), "color", palette[idx++ % palette.length]));
                }
            } else if (lower.contains("tax") || lower.contains("harvest")) {
                chartTitle = "Tax-Loss Harvesting Savings";
                sqlSummary = "SELECT ticker, estimated_tax_savings FROM tax_opportunities";
                int idx = 0;
                for (TaxOpportunity t : repository.findTaxOpportunities(hh.id())) {
                    chartPoints.add(java.util.Map.of("label", t.ticker() + "→" + t.replacementTicker(), "value", t.estimatedTaxSavings(), "color", palette[idx++ % palette.length]));
                }
            } else if (lower.contains("401") || lower.contains("plan") || lower.contains("retirement")) {
                chartTitle = "Retirement Plans Assets";
                sqlSummary = "SELECT plan_name, total_assets FROM retirement_plans";
                int idx = 0;
                for (RetirementPlan p : repository.findAllRetirementPlans()) {
                    chartPoints.add(java.util.Map.of("label", p.fiduciaryType(), "value", p.totalAssets(), "color", palette[idx++ % palette.length]));
                }
            } else {
                chartTitle = "Asset Allocation";
                sqlSummary = "SELECT asset_class, SUM(market_value) FROM holdings GROUP BY asset_class";
                int idx = 0;
                for (var entry : repository.findAllocationByAssetClass(hh.id()).entrySet()) {
                    chartPoints.add(java.util.Map.of("label", entry.getKey(), "value", entry.getValue(), "color", palette[idx++ % palette.length]));
                }
            }

            return new AiCommandResult(
                    "Asia",
                    "Here is your live **" + chartTitle + "** chart:",
                    false,
                    sqlSummary,
                    null,
                    chartPoints
            );
        }

        // 1. Direct DB Action: Approve / Reject Tax Harvest (e.g., "Approve TAX-01")
        Matcher taxMatcher = Pattern.compile("\\b(approve|reject)\\s+(tax-\\d+)\\b", Pattern.CASE_INSENSITIVE).matcher(raw);
        if (taxMatcher.find()) {
            String verb = taxMatcher.group(1).toUpperCase();
            String taxId = taxMatcher.group(2).toUpperCase();
            String status = "APPROVE".equals(verb) ? "APPROVED" : "REJECTED";
            repository.updateTaxOpportunityStatus(taxId, status, "WealthAgent AI (" + selectedAgent + ")", roleView);
            return new AiCommandResult(
                    "Tax & Estate Agent",
                    "Executed DB update: Tax-loss harvest " + taxId + " marked " + status + " in MySQL and logged to Audit Trail.",
                    true,
                    "UPDATE tax_opportunities SET status = '" + status + "' WHERE id = '" + taxId + "'",
                    orchestratorService.runAllAssignedAgents()
            );
        }

        // 2. Direct DB Action: Approve / Reject Workflow (e.g., "Approve APR-101")
        Matcher aprMatcher = Pattern.compile("\\b(approve|reject)\\s+(apr-\\d+)\\b", Pattern.CASE_INSENSITIVE).matcher(raw);
        if (aprMatcher.find()) {
            String verb = aprMatcher.group(1).toUpperCase();
            String aprId = aprMatcher.group(2).toUpperCase();
            String status = "APPROVE".equals(verb) ? "APPROVED" : "REJECTED";
            repository.updateApprovalStatus(aprId, status, "WealthAgent AI (" + selectedAgent + ")", roleView);
            return new AiCommandResult(
                    "Governance & DB Agent",
                    "Executed DB update: Approval workflow " + aprId + " marked " + status + " and recorded in audit_events.",
                    true,
                    "UPDATE approval_workflows SET status = '" + status + "' WHERE id = '" + aprId + "'",
                    orchestratorService.runAllAssignedAgents()
            );
        }

        // 3. Direct DB Action: Add Goal (e.g., "Add goal Emergency Reserve target 500000 year 2028")
        if ((lower.contains("add goal") || lower.contains("create goal")) && lower.matches(".*\\d+.*")) {
            BigDecimal amount = extractFirstAmount(raw, new BigDecimal("250000"));
            int year = extractYear(raw, 2030);
            String title = raw.replaceAll("(?i)(add|create)\\s+goal\\s+", "")
                    .replaceAll("(?i)target\\s+[\\d,$]+", "")
                    .replaceAll("(?i)year\\s+\\d{4}", "")
                    .trim();
            if (title.isBlank()) title = "Strategic Wealth Goal";

            Goal created = repository.insertGoal(hh.id(), title, "Custom Goal", amount, year);
            return new AiCommandResult(
                    "Portfolio & Wealth Agent",
                    "Inserted new goal '" + created.title() + "' ($" + String.format("%,.0f", created.targetAmount()) + " by " + created.targetYear() + ") into MySQL.",
                    true,
                    "INSERT INTO goals (id, title, target_amount, target_year) VALUES ('" + created.id() + "', ...)",
                    orchestratorService.runAllAssignedAgents()
            );
        }

        // 4. Direct DB Action: Add Account (e.g., "Add account High-Yield Cash balance 150000 at Chase")
        if (lower.contains("add account") || lower.contains("create account")) {
            BigDecimal balance = extractFirstAmount(raw, new BigDecimal("100000"));
            String custodian = "Fidelity Institutional";
            Matcher atMatcher = Pattern.compile("(?i)\\bat\\s+([A-Za-z0-9 .&]+)$").matcher(raw);
            if (atMatcher.find()) {
                custodian = atMatcher.group(1).trim();
            }
            String accName = raw.replaceAll("(?i)(add|create)\\s+account\\s+", "")
                    .replaceAll("(?i)balance\\s+[\\d,$]+", "")
                    .replaceAll("(?i)\\bat\\s+[A-Za-z0-9 .&]+$", "")
                    .trim();
            if (accName.isBlank()) accName = "WealthAgent Cash Reserve";

            Account acc = repository.insertAccount(hh.id(), accName, "Banking", custodian, balance);
            return new AiCommandResult(
                    "Portfolio & Wealth Agent",
                    "Inserted new account '" + acc.accountName() + "' at " + acc.custodian() + " ($" + String.format("%,.0f", acc.balance()) + ") and updated Household Net Worth.",
                    true,
                    "INSERT INTO accounts (...) + UPDATE households SET net_worth = net_worth + " + balance,
                    orchestratorService.runAllAssignedAgents()
            );
        }

        // 5. Direct DB Read: Any Table (accounts, holdings, goals, plans, tasks, trusts, audit)
        if (lower.contains("show accounts") || lower.contains("list accounts")) {
            List<Account> list = repository.findAccountsByHousehold(hh.id());
            StringBuilder sb = new StringBuilder("Accounts in MySQL97 (" + list.size() + "):\n");
            list.forEach(a -> sb.append("• ").append(a.accountName()).append(" (").append(a.custodian())
                    .append("): $").append(String.format("%,.2f", a.balance())).append("\n"));
            return new AiCommandResult("Wealth AI", sb.toString(), false, "SELECT * FROM accounts", null);
        }

        if (lower.contains("show holdings") || lower.contains("list holdings")) {
            List<Holding> list = repository.findHoldingsByHousehold(hh.id());
            StringBuilder sb = new StringBuilder("Holdings in MySQL97 (" + list.size() + "):\n");
            list.forEach(h -> sb.append("• ").append(h.ticker()).append(" — ").append(h.securityName())
                    .append(": $").append(String.format("%,.2f", h.marketValue())).append(" (ESG ").append(h.esgScore()).append(")\n"));
            return new AiCommandResult("Wealth AI", sb.toString(), false, "SELECT * FROM holdings", null);
        }

        if (lower.contains("show goals") || lower.contains("list goals")) {
            List<Goal> list = repository.findGoalsByHousehold(hh.id());
            StringBuilder sb = new StringBuilder("Goals in MySQL97 (" + list.size() + "):\n");
            list.forEach(g -> sb.append("• ").append(g.title()).append(": $")
                    .append(String.format("%,.0f", g.currentAmount())).append(" / $")
                    .append(String.format("%,.0f", g.targetAmount())).append(" (").append(g.targetYear()).append(")\n"));
            return new AiCommandResult("Wealth AI", sb.toString(), false, "SELECT * FROM goals", null);
        }

        if (lower.contains("audit") || lower.contains("log")) {
            List<AuditEvent> events = repository.findRecentAuditEvents();
            StringBuilder sb = new StringBuilder("Latest Audit Trail Events from MySQL:\n");
            events.stream().limit(5).forEach(ev ->
                    sb.append("• [").append(ev.actionType()).append("] ").append(ev.actor())
                            .append(" — ").append(ev.details()).append(" (").append(ev.eventTime()).append(")\n"));
            return new AiCommandResult(
                    "Governance & DB Agent",
                    sb.toString(),
                    false,
                    "SELECT * FROM audit_events ORDER BY event_time DESC",
                    null
            );
        }

        // 6. Run All Agents
        if (lower.contains("run all") || lower.contains("agents")) {
            List<AgentBriefing> briefings = orchestratorService.runAllAssignedAgents();
            StringBuilder sb = new StringBuilder("Executed all 4 pre-assigned WealthAgent workers against live DB:\n");
            briefings.forEach(b -> sb.append("• ").append(b.agentName()).append(": ").append(b.headline()).append("\n"));
            return new AiCommandResult(
                    "WealthAgent Orchestrator",
                    sb.toString(),
                    false,
                    "Parallel JDBC Execution across 4 Domain Agents",
                    briefings
            );
        }

        // 7. Default: Grounded Spring AI Copilot query (with conversation history!)
        String promptWithHistory = (history == null || history.isBlank())
                ? raw
                : "Recent conversation:\n" + history + "\n\nLatest user message: " + raw;
        AiCopilotResponse copilot = aiService.askCopilot(new AiCopilotRequest(promptWithHistory, roleView));
        return new AiCommandResult(
                "Asia",
                copilot.answer(),
                false,
                "Grounded DB Context (" + copilot.engineMode() + ")",
                null
        );
    }

    private BigDecimal extractFirstAmount(String text, BigDecimal fallback) {
        Matcher m = Pattern.compile("\\$?(\\d{4,12}(?:\\.\\d{1,2})?)").matcher(text.replace(",", ""));
        if (m.find()) {
            return new BigDecimal(m.group(1));
        }
        return fallback;
    }

    private int extractYear(String text, int fallback) {
        Matcher m = Pattern.compile("\\b(20[2-4]\\d)\\b").matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return fallback;
    }
}
