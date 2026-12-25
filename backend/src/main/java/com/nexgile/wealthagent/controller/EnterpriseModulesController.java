package com.nexgile.wealthagent.controller;

import com.nexgile.wealthagent.model.PortalModels.CalculationDisclosure;
import com.nexgile.wealthagent.model.PortalModels.Holding;
import com.nexgile.wealthagent.model.PortalModels.Household;
import com.nexgile.wealthagent.repository.EnterpriseJdbcRepository;
import com.nexgile.wealthagent.repository.WealthJdbcRepository;
import com.nexgile.wealthagent.service.CalculationEngineService;
import com.nexgile.wealthagent.service.RbacService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "https://nexgile-wealthagent-frontend-production.up.railway.app"
})
public class EnterpriseModulesController {

    private final EnterpriseJdbcRepository enterpriseRepo;
    private final WealthJdbcRepository wealthRepo;
    private final CalculationEngineService calcEngine;
    private final RbacService rbacService;

    public EnterpriseModulesController(
            EnterpriseJdbcRepository enterpriseRepo,
            WealthJdbcRepository wealthRepo,
            CalculationEngineService calcEngine,
            RbacService rbacService
    ) {
        this.enterpriseRepo = enterpriseRepo;
        this.wealthRepo = wealthRepo;
        this.calcEngine = calcEngine;
        this.rbacService = rbacService;
    }

    @GetMapping("/tax-estate/extended")
    public Map<String, Object> getTaxEstateExtended(
            @RequestParam(defaultValue = "74") int age,
            @RequestParam(defaultValue = "1850000") BigDecimal iraBalance
    ) {
        return Map.of(
                "estatesTrusts", enterpriseRepo.findEstatesAndTrusts(),
                "philanthropy", enterpriseRepo.findPhilanthropyDafs(),
                "rmdAndRoth", calcEngine.calculateRmdAndRoth(iraBalance, age)
        );
    }

    @GetMapping("/advisor/analytics")
    public Map<String, Object> getAdvisorAnalytics(
            @RequestParam(defaultValue = "10") int years,
            @RequestParam(defaultValue = "120000") double annualContribution
    ) {
        Household hh = wealthRepo.findPrimaryHousehold();
        return Map.of(
                "monteCarlo", calcEngine.runMonteCarlo(hh, years, annualContribution),
                "stressTests", calcEngine.runStressTests(hh),
                "rebalancePreview", calcEngine.generateRebalancePreview(),
                "tasks", enterpriseRepo.findAdvisorTasks(),
                "disclosure", new CalculationDisclosure(
                        hh.asOfDate(),
                        "10,000-Path Geometric Brownian Motion & Historical Shock Replay",
                        "Expected return 7.4%, volatility 12.1%; scenarios never alter books of record.",
                        "Tax drag estimates assume 37% short-term / 20% long-term federal rates.",
                        "Simulations are probabilistic and do not guarantee future market performance.",
                        true,
                        false
                )
        );
    }

    @PostMapping("/advisor/tasks")
    public List<Map<String, Object>> createAdvisorTask(@RequestBody Map<String, String> body) {
        enterpriseRepo.createAdvisorTask(
                body.getOrDefault("title", "Follow up with client"),
                body.getOrDefault("clientName", "Elena Vance"),
                body.getOrDefault("category", "Advisory"),
                body.getOrDefault("dueDate", "2026-12-31"),
                body.getOrDefault("priority", "MEDIUM")
        );
        wealthRepo.recordAuditEvent("Advisor Workstation", "ADVISOR", "TASK_CREATED", "TSK",
                "Created advisor task: " + body.getOrDefault("title", ""));
        return enterpriseRepo.findAdvisorTasks();
    }

    @PostMapping("/advisor/tasks/{id}/complete")
    public List<Map<String, Object>> completeAdvisorTask(@PathVariable String id) {
        enterpriseRepo.completeAdvisorTask(id);
        wealthRepo.recordAuditEvent("Advisor Workstation", "ADVISOR", "TASK_COMPLETED", id, "Completed advisor task " + id);
        return enterpriseRepo.findAdvisorTasks();
    }

    @GetMapping("/reports/export")
    public ResponseEntity<String> exportHoldingsCsv() {
        Household hh = wealthRepo.findPrimaryHousehold();
        List<Holding> holdings = wealthRepo.findHoldingsByHousehold(hh.id());
        StringBuilder csv = new StringBuilder("Ticker,Security Name,Asset Class,Sector,Shares,Market Value,Cost Basis,ESG Score\n");
        for (Holding h : holdings) {
            csv.append(String.format("%s,\"%s\",%s,%s,%s,%s,%s,%d\n",
                    h.ticker(), h.securityName(), h.assetClass(), h.sector(),
                    h.shares(), h.marketValue(), h.costBasis(), h.esgScore()));
        }
        wealthRepo.recordAuditEvent("Reporting Engine", "ADVISOR", "REPORT_EXPORTED", hh.id(),
                "Exported client-branded holdings & ESG CSV report");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=nexgile-wealthagent-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    @GetMapping("/notifications")
    public List<Map<String, Object>> getNotifications() {
        return enterpriseRepo.findNotifications();
    }

    @PostMapping("/notifications/{id}/read")
    public List<Map<String, Object>> markRead(@PathVariable String id) {
        enterpriseRepo.markNotificationRead(id);
        return enterpriseRepo.findNotifications();
    }

    @GetMapping("/integrations")
    public List<Map<String, Object>> getIntegrations() {
        return enterpriseRepo.findIntegrations();
    }

    @PostMapping("/integrations/{id}/toggle")
    public List<Map<String, Object>> toggleIntegration(
            @PathVariable String id,
            @RequestHeader(value = "X-Role", required = false) String roleHeader
    ) {
        rbacService.requireAdmin(roleHeader);
        enterpriseRepo.toggleIntegrationStatus(id);
        wealthRepo.recordAuditEvent("Integration Hub", "SYSTEM_ADMIN", "ADAPTER_TOGGLED", id,
                "Toggled sandbox integration adapter status for " + id);
        return enterpriseRepo.findIntegrations();
    }

    @GetMapping("/imports/transactions")
    public List<Map<String, Object>> listTransactions() {
        return enterpriseRepo.findTransactions();
    }

    @PostMapping("/imports/transactions")
    public Map<String, Object> importTransactions(@RequestBody Map<String, String> body) {
        String csv = body.getOrDefault("csv", "");
        Map<String, Object> summary = enterpriseRepo.importTransactionsCsv(csv);
        wealthRepo.recordAuditEvent("Data Import Engine", "OPERATIONS", "CSV_IMPORT",
                String.valueOf(summary.get("batchId")),
                "Imported " + summary.get("importedCount") + " txns, skipped " + summary.get("duplicateSkippedCount") + " duplicates");
        return summary;
    }

    @GetMapping("/admin/overview")
    public Map<String, Object> getAdminOverview() {
        return Map.of(
                "featureFlags", enterpriseRepo.findFeatureFlags(),
                "systemHealth", Map.of(
                        "database", "UP (JDBC Connected)",
                        "aiEngine", "UP (5 Pre-Assigned Agents Ready)",
                        "backgroundJobs", "Healthy (Reconciliation & Wash-Sale Monitor)",
                        "securityBoundary", "RBAC + Audit Logging Active (Demo Mode)"
                )
        );
    }

    @PostMapping("/admin/flags/{key}/toggle")
    public Map<String, Object> toggleFlag(
            @PathVariable String key,
            @RequestHeader(value = "X-Role", required = false) String roleHeader
    ) {
        rbacService.requireAdmin(roleHeader);
        enterpriseRepo.toggleFeatureFlag(key);
        wealthRepo.recordAuditEvent("Enterprise Admin", "SYSTEM_ADMIN", "FLAG_TOGGLED", key, "Toggled feature flag " + key);
        return getAdminOverview();
    }
}
