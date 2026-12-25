package com.nexgile.wealthagent.controller;

import com.nexgile.wealthagent.model.PortalModels.*;
import com.nexgile.wealthagent.repository.WealthJdbcRepository;
import com.nexgile.wealthagent.service.AiDatabaseActionService;
import com.nexgile.wealthagent.service.AiDatabaseActionService.AiCommandResult;
import com.nexgile.wealthagent.service.RbacService;
import com.nexgile.wealthagent.service.WealthAgentOrchestratorService;
import com.nexgile.wealthagent.service.WealthAiService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "https://nexgile-wealthagent-frontend-production.up.railway.app"
})
public class WealthPortalController {

    private final WealthJdbcRepository repository;
    private final WealthAiService aiService;
    private final WealthAgentOrchestratorService orchestratorService;
    private final AiDatabaseActionService aiDatabaseActionService;
    private final RbacService rbacService;

    public WealthPortalController(
            WealthJdbcRepository repository,
            WealthAiService aiService,
            WealthAgentOrchestratorService orchestratorService,
            AiDatabaseActionService aiDatabaseActionService,
            RbacService rbacService
    ) {
        this.repository = repository;
        this.aiService = aiService;
        this.orchestratorService = orchestratorService;
        this.aiDatabaseActionService = aiDatabaseActionService;
        this.rbacService = rbacService;
    }

    @GetMapping("/dashboard")
    public DashboardPayload getDashboard() {
        Household hh = repository.findPrimaryHousehold();
        return new DashboardPayload(
                hh,
                repository.findAccountsByHousehold(hh.id()),
                repository.findHoldingsByHousehold(hh.id()),
                repository.findGoalsByHousehold(hh.id()),
                repository.findDocumentsByHousehold(hh.id()),
                repository.findAllocationByAssetClass(hh.id()),
                new CalculationDisclosure(
                        hh.asOfDate(),
                        "Time-Weighted Return (TWR) & Daily Custodian Lot Reconciliation",
                        "Aggregated across 5 custodial feeds; benchmarks weighted to 60/30/10 policy.",
                        "Net of fund expense ratios; advisory fee impact shown separately in quarterly attribution.",
                        "Private real estate (BX) valued on latest quarterly NAV; scenarios never alter books of record.",
                        true,
                        false
                )
        );
    }

    @GetMapping("/tax-estate")
    public List<TaxOpportunity> getTaxOpportunities() {
        Household hh = repository.findPrimaryHousehold();
        return repository.findTaxOpportunities(hh.id());
    }

    @PostMapping("/tax-estate/{id}/decision")
    public List<TaxOpportunity> decideTaxOpportunity(
            @PathVariable String id,
            @RequestHeader(value = "X-Role", required = false) String roleHeader,
            @RequestBody Map<String, String> body
    ) {
        rbacService.requireApprovalAuthority(roleHeader);
        String status = body.getOrDefault("status", "APPROVED");
        String actor = body.getOrDefault("actor", "Marcus Sterling, CFA");
        String role = body.getOrDefault("role", "ADVISOR");
        repository.updateTaxOpportunityStatus(id, status, actor, role);
        return getTaxOpportunities();
    }

    @GetMapping("/retirement")
    public Map<String, Object> getRetirementOverview() {
        return Map.of(
                "plans", repository.findAllRetirementPlans(),
                "participant", repository.findParticipantAccount()
        );
    }

    @GetMapping("/governance")
    public Map<String, Object> getGovernance() {
        return Map.of(
                "approvals", repository.findAllApprovals(),
                "auditEvents", repository.findRecentAuditEvents()
        );
    }

    @PostMapping("/governance/approvals/{id}/decision")
    public Map<String, Object> decideApproval(
            @PathVariable String id,
            @RequestHeader(value = "X-Role", required = false) String roleHeader,
            @RequestBody Map<String, String> body
    ) {
        rbacService.requireApprovalAuthority(roleHeader);
        String status = body.getOrDefault("status", "APPROVED");
        String actor = body.getOrDefault("actor", "Marcus Sterling, CFA");
        String role = body.getOrDefault("role", "ADVISOR");
        repository.updateApprovalStatus(id, status, actor, role);
        return getGovernance();
    }

    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam("q") String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.globalSearch(query.trim());
    }

    @PostMapping("/ai/copilot")
    public AiCopilotResponse askCopilot(@RequestBody AiCopilotRequest request) {
        return aiService.askCopilot(request);
    }

    @PostMapping("/ai/command")
    public AiCommandResult executeAiDbCommand(@RequestBody Map<String, String> body) {
        String prompt = body.getOrDefault("prompt", "");
        String history = body.getOrDefault("history", "");
        String agent = body.getOrDefault("agent", "Wealth AI");
        String role = body.getOrDefault("roleView", "Advisor & Compliance");
        String combined = history.isBlank() ? prompt : "Recent conversation:\n" + history + "\n\nCurrent question: " + prompt;
        return aiDatabaseActionService.executeCommand(prompt.isBlank() ? combined : prompt, agent, role);
    }

    @GetMapping("/agents/roster")
    public List<AgentBriefing> getAssignedAgentsRoster() {
        return orchestratorService.runAllAssignedAgents();
    }

    @PostMapping("/agents/run-all")
    public List<AgentBriefing> runAllAgents() {
        repository.recordAuditEvent("WealthAgent Orchestrator", "SYSTEM_AGENT", "AGENTS_EXECUTED",
                "AGT-ALL", "Executed 4 pre-assigned domain agents in parallel");
        return orchestratorService.runAllAssignedAgents();
    }
}
