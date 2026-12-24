package com.nexgile.wealthagent.repository;

import com.nexgile.wealthagent.model.PortalModels.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class WealthJdbcRepository {

    private final JdbcTemplate jdbc;

    public WealthJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Household findPrimaryHousehold() {
        return jdbc.queryForObject(
                "SELECT id, name, primary_client, advisor_team, risk_profile, net_worth, ytd_return_pct, benchmark_return_pct, as_of_date FROM households LIMIT 1",
                (rs, rowNum) -> new Household(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("primary_client"),
                        rs.getString("advisor_team"),
                        rs.getString("risk_profile"),
                        rs.getBigDecimal("net_worth"),
                        rs.getBigDecimal("ytd_return_pct"),
                        rs.getBigDecimal("benchmark_return_pct"),
                        rs.getString("as_of_date")
                )
        );
    }

    public List<Account> findAccountsByHousehold(String householdId) {
        return jdbc.query(
                "SELECT * FROM accounts WHERE household_id = ? ORDER BY balance DESC",
                (rs, rowNum) -> new Account(
                        rs.getString("id"),
                        rs.getString("household_id"),
                        rs.getString("account_name"),
                        rs.getString("account_type"),
                        rs.getString("custodian"),
                        rs.getBigDecimal("balance"),
                        rs.getBigDecimal("cost_basis"),
                        rs.getBigDecimal("unrealized_gain"),
                        rs.getString("freshness_status"),
                        rs.getString("last_synced_at")
                ),
                householdId
        );
    }

    public List<Holding> findHoldingsByHousehold(String householdId) {
        return jdbc.query(
                """
                SELECT h.* FROM holdings h
                JOIN accounts a ON h.account_id = a.id
                WHERE a.household_id = ?
                ORDER BY h.market_value DESC
                """,
                (rs, rowNum) -> new Holding(
                        rs.getString("id"),
                        rs.getString("account_id"),
                        rs.getString("ticker"),
                        rs.getString("security_name"),
                        rs.getString("asset_class"),
                        rs.getString("sector"),
                        rs.getBigDecimal("shares"),
                        rs.getBigDecimal("market_value"),
                        rs.getBigDecimal("cost_basis"),
                        rs.getInt("esg_score")
                ),
                householdId
        );
    }

    public Map<String, BigDecimal> findAllocationByAssetClass(String householdId) {
        Map<String, BigDecimal> allocation = new LinkedHashMap<>();
        jdbc.query(
                """
                SELECT h.asset_class, SUM(h.market_value) AS total_val
                FROM holdings h
                JOIN accounts a ON h.account_id = a.id
                WHERE a.household_id = ?
                GROUP BY h.asset_class
                ORDER BY total_val DESC
                """,
                rs -> {
                    allocation.put(rs.getString("asset_class"), rs.getBigDecimal("total_val"));
                },
                householdId
        );
        return allocation;
    }

    public List<Goal> findGoalsByHousehold(String householdId) {
        return jdbc.query(
                "SELECT * FROM goals WHERE household_id = ? ORDER BY target_year ASC",
                (rs, rowNum) -> new Goal(
                        rs.getString("id"),
                        rs.getString("household_id"),
                        rs.getString("title"),
                        rs.getString("category"),
                        rs.getBigDecimal("target_amount"),
                        rs.getBigDecimal("current_amount"),
                        rs.getInt("target_year"),
                        rs.getString("priority"),
                        rs.getString("funding_status")
                ),
                householdId
        );
    }

    public List<VaultDocument> findDocumentsByHousehold(String householdId) {
        return jdbc.query(
                "SELECT id, household_id, title, ai_category, doc_version, shared_with, signature_status, uploaded_at FROM vault_documents WHERE household_id = ? ORDER BY uploaded_at DESC",
                (rs, rowNum) -> new VaultDocument(
                        rs.getString("id"),
                        rs.getString("household_id"),
                        rs.getString("title"),
                        rs.getString("ai_category"),
                        rs.getString("doc_version"),
                        rs.getString("shared_with"),
                        rs.getString("signature_status"),
                        rs.getString("uploaded_at")
                ),
                householdId
        );
    }

    public List<TaxOpportunity> findTaxOpportunities(String householdId) {
        return jdbc.query(
                "SELECT id, household_id, account_name, ticker, replacement_ticker, harvest_loss, estimated_tax_savings, wash_sale_clear_date, status FROM tax_opportunities WHERE household_id = ? ORDER BY estimated_tax_savings DESC",
                (rs, rowNum) -> new TaxOpportunity(
                        rs.getString("id"),
                        rs.getString("household_id"),
                        rs.getString("account_name"),
                        rs.getString("ticker"),
                        rs.getString("replacement_ticker"),
                        rs.getBigDecimal("harvest_loss"),
                        rs.getBigDecimal("estimated_tax_savings"),
                        rs.getString("wash_sale_clear_date"),
                        rs.getString("status")
                ),
                householdId
        );
    }

    public void updateTaxOpportunityStatus(String id, String status, String actor, String role) {
        jdbc.update("UPDATE tax_opportunities SET status = ? WHERE id = ?", status, id);
        recordAuditEvent(actor, role, "TAX_HARVEST_" + status, id,
                "Updated tax-loss harvesting opportunity " + id + " to " + status);
    }

    public List<RetirementPlan> findAllRetirementPlans() {
        return jdbc.query(
                "SELECT * FROM retirement_plans ORDER BY total_assets DESC",
                (rs, rowNum) -> new RetirementPlan(
                        rs.getString("id"),
                        rs.getString("plan_name"),
                        rs.getString("sponsor_name"),
                        rs.getString("fiduciary_type"),
                        rs.getBigDecimal("total_assets"),
                        rs.getInt("participants_count"),
                        rs.getBigDecimal("participation_rate_pct"),
                        rs.getBigDecimal("avg_deferral_pct"),
                        rs.getString("ips_status"),
                        rs.getString("form_5500_status"),
                        rs.getBigDecimal("per_participant_fee"),
                        rs.getBigDecimal("benchmark_fee")
                )
        );
    }

    public ParticipantAccount findParticipantAccount() {
        return jdbc.queryForObject(
                "SELECT * FROM participant_accounts LIMIT 1",
                (rs, rowNum) -> new ParticipantAccount(
                        rs.getString("id"),
                        rs.getString("plan_id"),
                        rs.getString("participant_name"),
                        rs.getBigDecimal("balance"),
                        rs.getBigDecimal("roth_pct"),
                        rs.getBigDecimal("traditional_pct"),
                        rs.getBigDecimal("deferral_pct"),
                        rs.getBigDecimal("employer_match_pct"),
                        rs.getBigDecimal("vested_pct"),
                        rs.getBigDecimal("projected_monthly_income"),
                        rs.getInt("readiness_score")
                )
        );
    }

    public List<ApprovalWorkflow> findAllApprovals() {
        return jdbc.query(
                "SELECT * FROM approval_workflows ORDER BY created_at DESC",
                (rs, rowNum) -> new ApprovalWorkflow(
                        rs.getString("id"),
                        rs.getString("item_type"),
                        rs.getString("title"),
                        rs.getString("requested_by"),
                        rs.getString("impact_summary"),
                        rs.getString("status"),
                        rs.getString("created_at")
                )
        );
    }

    public void updateApprovalStatus(String id, String status, String actor, String role) {
        jdbc.update("UPDATE approval_workflows SET status = ? WHERE id = ?", status, id);
        recordAuditEvent(actor, role, "WORKFLOW_" + status, id,
                "Workflow item " + id + " marked as " + status + " via Governance Portal");
    }

    public List<AuditEvent> findRecentAuditEvents() {
        return jdbc.query(
                "SELECT * FROM audit_events ORDER BY event_time DESC",
                (rs, rowNum) -> new AuditEvent(
                        rs.getString("id"),
                        rs.getString("actor"),
                        rs.getString("actor_role"),
                        rs.getString("action_type"),
                        rs.getString("entity_ref"),
                        rs.getString("details"),
                        rs.getString("event_time")
                )
        );
    }

    public void recordAuditEvent(String actor, String actorRole, String actionType, String entityRef, String details) {
        String id = "AUD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " IST";
        jdbc.update(
                "INSERT INTO audit_events (id, actor, actor_role, action_type, entity_ref, details, event_time) VALUES (?, ?, ?, ?, ?, ?, ?)",
                id, actor, actorRole, actionType, entityRef, details, now
        );
    }

    public Goal insertGoal(String householdId, String title, String category, BigDecimal targetAmount, int targetYear) {
        String id = "GOL-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        jdbc.update(
                "INSERT INTO goals (id, household_id, title, category, target_amount, current_amount, target_year, priority, funding_status) VALUES (?, ?, ?, ?, ?, 0.00, ?, 'HIGH', 'ON_TRACK')",
                id, householdId, title, category, targetAmount, targetYear
        );
        recordAuditEvent("WealthAgent AI", "AI_DB_AGENT", "GOAL_CREATED", id,
                "Created goal '" + title + "' ($" + targetAmount + ", target " + targetYear + ") via AI Copilot");
        return new Goal(id, householdId, title, category, targetAmount, BigDecimal.ZERO, targetYear, "HIGH", "ON_TRACK");
    }

    public Account insertAccount(String householdId, String accountName, String accountType, String custodian, BigDecimal balance) {
        String id = "ACC-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " IST";
        jdbc.update(
                "INSERT INTO accounts (id, household_id, account_name, account_type, custodian, balance, cost_basis, unrealized_gain, freshness_status, last_synced_at) VALUES (?, ?, ?, ?, ?, ?, ?, 0.00, 'LIVE', ?)",
                id, householdId, accountName, accountType, custodian, balance, balance, now
        );
        jdbc.update("UPDATE households SET net_worth = net_worth + ? WHERE id = ?", balance, householdId);
        recordAuditEvent("WealthAgent AI", "AI_DB_AGENT", "ACCOUNT_ADDED", id,
                "Added " + accountType + " account '" + accountName + "' at " + custodian + " ($" + balance + ")");
        return new Account(id, householdId, accountName, accountType, custodian, balance, balance, BigDecimal.ZERO, "LIVE", now);
    }

    public List<SearchResult> globalSearch(String query) {
        String pattern = "%" + query.toLowerCase() + "%";
        List<SearchResult> results = new ArrayList<>();

        jdbc.query("SELECT id, account_name, custodian, account_type FROM accounts WHERE LOWER(account_name) LIKE ? OR LOWER(custodian) LIKE ?",
                rs -> {
                    results.add(new SearchResult("Account", rs.getString("id"), rs.getString("account_name"),
                            rs.getString("custodian") + " • " + rs.getString("account_type")));
                }, pattern, pattern);

        jdbc.query("SELECT id, ticker, security_name, asset_class FROM holdings WHERE LOWER(ticker) LIKE ? OR LOWER(security_name) LIKE ?",
                rs -> {
                    results.add(new SearchResult("Holding", rs.getString("id"), rs.getString("ticker") + " — " + rs.getString("security_name"),
                            rs.getString("asset_class")));
                }, pattern, pattern);

        jdbc.query("SELECT id, title, category, funding_status FROM goals WHERE LOWER(title) LIKE ? OR LOWER(category) LIKE ?",
                rs -> {
                    results.add(new SearchResult("Goal", rs.getString("id"), rs.getString("title"),
                            rs.getString("category") + " • " + rs.getString("funding_status")));
                }, pattern, pattern);

        jdbc.query("SELECT id, plan_name, sponsor_name, fiduciary_type FROM retirement_plans WHERE LOWER(plan_name) LIKE ? OR LOWER(sponsor_name) LIKE ?",
                rs -> {
                    results.add(new SearchResult("Retirement Plan", rs.getString("id"), rs.getString("plan_name"),
                            rs.getString("sponsor_name") + " • " + rs.getString("fiduciary_type")));
                }, pattern, pattern);

        jdbc.query("SELECT id, title, ai_category, signature_status FROM vault_documents WHERE LOWER(title) LIKE ? OR LOWER(ai_category) LIKE ?",
                rs -> {
                    results.add(new SearchResult("Document", rs.getString("id"), rs.getString("title"),
                            rs.getString("ai_category") + " • " + rs.getString("signature_status")));
                }, pattern, pattern);

        return results;
    }
}
