package com.nexgile.wealthagent;

import com.nexgile.wealthagent.controller.AuthController;
import com.nexgile.wealthagent.controller.EnterpriseModulesController;
import com.nexgile.wealthagent.controller.WealthPortalController;
import com.nexgile.wealthagent.model.PortalModels.AiCopilotRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("h2")
class WealthPortalControllerTest {

    @Autowired
    private WealthPortalController controller;

    @Autowired
    private EnterpriseModulesController enterpriseController;

    @Autowired
    private AuthController authController;

    @Test
    void dashboardLoadsSeededHouseholdAndAccounts() {
        var dashboard = controller.getDashboard();
        assertNotNull(dashboard.household());
        assertEquals("Vance Family Household", dashboard.household().name());
        assertEquals(5, dashboard.accounts().size());
        assertTrue(dashboard.disclosure().advisorReviewed());
        assertFalse(dashboard.disclosure().altersBooksOfRecord());
    }

    @Test
    void globalSearchFindsEntitiesAcrossModules() {
        var results = controller.search("Vance");
        assertFalse(results.isEmpty());
    }

    @Test
    void copilotRespondsWithGroundedContext() {
        var response = controller.askCopilot(new AiCopilotRequest("Summarize tax-loss harvesting", "ADVISOR"));
        assertNotNull(response.answer());
        assertFalse(response.answer().isBlank());
        assertNotNull(response.disclosure());
    }

    @Test
    void assignedAgentsRosterRunsAllFourAgents() {
        var agents = controller.getAssignedAgentsRoster();
        assertEquals(4, agents.size());
        assertTrue(agents.stream().allMatch(a -> "READY_ASSIGNED".equals(a.status())));
    }

    @Test
    void aiCommandCanCreateGoalDirectlyInDatabase() {
        var result = controller.executeAiDbCommand(java.util.Map.of(
                "prompt", "Add goal Family Aviation Fund target 900000 year 2031",
                "agent", "Portfolio & Wealth Agent",
                "roleView", "Advisor & Compliance"
        ));
        assertTrue(result.databaseMutated());
        assertTrue(result.reply().contains("Family Aviation Fund"));
    }

    @Test
    void enterpriseModulesSupportMonteCarloAndDuplicateSafeCsvImport() {
        var analytics = enterpriseController.getAdvisorAnalytics(10, 120000);
        assertNotNull(analytics.get("monteCarlo"));
        assertNotNull(analytics.get("stressTests"));

        String csv = "account_id,tx_date,ticker,tx_type,amount\nACC-01,2026-12-23,QUAL,BUY,50000.00\nACC-01,2026-12-23,QUAL,BUY,50000.00";
        var importRes = enterpriseController.importTransactions(java.util.Map.of("csv", csv));
        assertEquals(1, importRes.get("importedCount"));
        assertEquals(1, importRes.get("duplicateSkippedCount"));
    }

    @Test
    void authSupportsRegisterLoginAndGoogleSignIn() {
        var reg = authController.register(java.util.Map.of(
                "email", "investor@nexgile.ai",
                "fullName", "Elena Vance",
                "password", "SecurePass123",
                "roleName", "Individual Client / Household Owner"
        ));
        assertEquals(200, reg.getStatusCode().value());

        var google = authController.googleSignIn(java.util.Map.of(
                "idToken", "demo-google-token",
                "email", "founder.google@nexgile.ai",
                "fullName", "Prakash Chakali"
        ));
        assertEquals(200, google.getStatusCode().value());
    }

    @Test
    void rbacBlocksUnauthorizedRoleFromAdminFlagToggle() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () ->
                enterpriseController.toggleFlag("ai_db_copilot", "Retirement Participant")
        );
    }
}
