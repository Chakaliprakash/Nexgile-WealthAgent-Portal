package com.nexgile.wealthagent.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;

@Repository
public class EnterpriseJdbcRepository {

    private final JdbcTemplate jdbc;

    public EnterpriseJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> findEstatesAndTrusts() {
        return jdbc.queryForList("SELECT * FROM estates_trusts ORDER BY estimated_value DESC");
    }

    public List<Map<String, Object>> findPhilanthropyDafs() {
        return jdbc.queryForList("SELECT * FROM philanthropy_dafs ORDER BY balance DESC");
    }

    public List<Map<String, Object>> findAdvisorTasks() {
        return jdbc.queryForList("SELECT * FROM advisor_tasks ORDER BY status DESC, due_date ASC");
    }

    public void createAdvisorTask(String title, String clientName, String category, String dueDate, String priority) {
        String id = "TSK-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        jdbc.update(
                "INSERT INTO advisor_tasks (id, title, client_name, category, due_date, priority, status) VALUES (?, ?, ?, ?, ?, ?, 'OPEN')",
                id, title, clientName, category, dueDate, priority
        );
    }

    public void completeAdvisorTask(String id) {
        jdbc.update("UPDATE advisor_tasks SET status = 'COMPLETED' WHERE id = ?", id);
    }

    public List<Map<String, Object>> findNotifications() {
        return jdbc.queryForList("SELECT * FROM notifications ORDER BY is_read ASC, created_at DESC");
    }

    public void markNotificationRead(String id) {
        jdbc.update("UPDATE notifications SET is_read = true WHERE id = ?", id);
    }

    public List<Map<String, Object>> findIntegrations() {
        return jdbc.queryForList("SELECT * FROM integrations ORDER BY id ASC");
    }

    public void toggleIntegrationStatus(String id) {
        jdbc.update(
                "UPDATE integrations SET status = CASE WHEN status = 'CONNECTED' THEN 'OUTAGE_SIMULATED' ELSE 'CONNECTED' END WHERE id = ?",
                id
        );
    }

    public List<Map<String, Object>> findFeatureFlags() {
        return jdbc.queryForList("SELECT * FROM feature_flags ORDER BY flag_key ASC");
    }

    public void toggleFeatureFlag(String key) {
        jdbc.update("UPDATE feature_flags SET enabled = NOT enabled WHERE flag_key = ?", key);
    }

    public List<Map<String, Object>> findTransactions() {
        return jdbc.queryForList("SELECT * FROM transactions ORDER BY tx_date DESC");
    }

    public Map<String, Object> importTransactionsCsv(String csvContent) {
        int imported = 0;
        int duplicates = 0;
        List<String> errors = new ArrayList<>();
        String batchId = "CSV-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

        String[] lines = csvContent.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.toLowerCase().startsWith("account_id,")) continue;

            String[] cols = line.split(",");
            if (cols.length < 5) {
                errors.add("Row " + (i + 1) + ": Expected 5 columns (account_id,tx_date,ticker,tx_type,amount)");
                continue;
            }
            String accountId = cols[0].trim();
            String txDate = cols[1].trim();
            String ticker = cols[2].trim().toUpperCase();
            String txType = cols[3].trim().toUpperCase();
            BigDecimal amount;
            try {
                amount = new BigDecimal(cols[4].trim());
            } catch (NumberFormatException ex) {
                errors.add("Row " + (i + 1) + ": Invalid decimal amount '" + cols[4].trim() + "'");
                continue;
            }

            Integer existing = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM transactions WHERE account_id = ? AND tx_date = ? AND ticker = ? AND tx_type = ? AND amount = ?",
                    Integer.class, accountId, txDate, ticker, txType, amount
            );
            if (existing != null && existing > 0) {
                duplicates++;
                continue;
            }

            String id = "TXN-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
            jdbc.update(
                    "INSERT INTO transactions (id, account_id, tx_date, ticker, tx_type, amount, source_batch) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    id, accountId, txDate, ticker, txType, amount, batchId
            );
            imported++;
        }

        return Map.of(
                "batchId", batchId,
                "importedCount", imported,
                "duplicateSkippedCount", duplicates,
                "errors", errors
        );
    }
}
