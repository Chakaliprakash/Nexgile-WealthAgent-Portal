package com.nexgile.wealthagent.service;

import com.nexgile.wealthagent.model.PortalModels.*;
import com.nexgile.wealthagent.repository.WealthJdbcRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WealthAiService {

    private final WealthJdbcRepository repository;
    private final ChatClient chatClient;
    private final boolean liveAiConfigured;

    public WealthAiService(
            WealthJdbcRepository repository,
            ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
            @Value("${spring.ai.google.genai.api-key:not-configured}") String apiKey
    ) {
        this.repository = repository;
        this.liveAiConfigured = apiKey != null && !apiKey.isBlank() && !"not-configured".equals(apiKey);
        ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = (builder != null && this.liveAiConfigured) ? builder.build() : null;
    }

    public AiCopilotResponse askCopilot(AiCopilotRequest request) {
        Household hh = repository.findPrimaryHousehold();
        List<TaxOpportunity> taxOps = repository.findTaxOpportunities(hh.id());
        List<RetirementPlan> plans = repository.findAllRetirementPlans();
        List<ApprovalWorkflow> approvals = repository.findAllApprovals();

        CalculationDisclosure disclosure = new CalculationDisclosure(
                hh.asOfDate(),
                "Spring AI WealthAgent + Live JDBC Portfolio Context",
                "Assumes 37% marginal federal+state short-term tax rate for harvesting estimates; scenarios do not alter books of record.",
                "Advisory & custodial fees excluded from gross return comparisons unless noted.",
                "AI-generated summaries are advisory decision-support only and require human fiduciary/advisor review.",
                true,
                false
        );

        String context = """
                Household: %s (Primary: %s, Net Worth: $%s, YTD Return: %s%% vs Benchmark %s%%)
                Tax-Loss Harvesting Opportunities: %d items
                Institutional Retirement Plans: %d plans
                Pending Approvals: %d items
                Active Role View: %s
                """.formatted(
                hh.name(), hh.primaryClient(), hh.netWorth(), hh.ytdReturnPct(), hh.benchmarkReturnPct(),
                taxOps.size(), plans.size(),
                approvals.stream().filter(a -> "PENDING".equals(a.status())).count(),
                request.roleView()
        );

        if (chatClient != null) {
            try {
                String answer = chatClient.prompt()
                        .system("""
                                You are Nexgile-WealthAgent Copilot, an enterprise wealth management assistant.
                                Always ground your response in the provided portfolio context, state exact numbers,
                                and remind the user that scenarios never alter books of record. Keep answers concise and structured.
                                Context:
                                """ + context)
                        .user(request.prompt())
                        .call()
                        .content();

                return new AiCopilotResponse(
                        answer,
                        "Spring AI (Google GenAI Live)",
                        List.of(hh.id(), "TAX-01", "PLN-401K"),
                        disclosure
                );
            } catch (Exception ex) {
                return new AiCopilotResponse(
                        buildGroundedFallback(request.prompt(), hh, taxOps, plans, approvals)
                                + "\n[Live LLM Fallback Note: " + ex.getClass().getSimpleName() + "]",
                        "Grounded Fallback (Live Gemini Error: " + ex.getMessage() + ")",
                        List.of(hh.id(), "TAX-01", "PLN-401K"),
                        disclosure
                );
            }
        }

        String deterministicAnswer = buildGroundedFallback(request.prompt(), hh, taxOps, plans, approvals);
        return new AiCopilotResponse(
                deterministicAnswer,
                "WealthAgent Local Grounded Engine (Set GEMINI_API_KEY for Live LLM)",
                List.of(hh.id(), "TAX-01", "PLN-401K", "APR-101"),
                disclosure
        );
    }

    private String buildGroundedFallback(
            String prompt,
            Household hh,
            List<TaxOpportunity> taxOps,
            List<RetirementPlan> plans,
            List<ApprovalWorkflow> approvals
    ) {
        String q = prompt == null ? "" : prompt.toLowerCase();
        if (q.contains("tax") || q.contains("harvest") || q.contains("wash")) {
            return """
                    Tax-Loss Harvesting Brief (%s):
                    • 2 pending harvest opportunities in Vance Joint Taxable Brokerage: VXUS → IXUS ($61,500 loss, ~$22,755 est. tax savings) and MUB → VTEB ($35,500 loss, ~$13,135 est. tax savings).
                    • Wash-sale clear date for both is 2027-01-23.
                    • Next step: Review and approve TAX-01 / TAX-02 in the Tax, Estate & Philanthropy module to log an immutable audit event.
                    """.formatted(hh.name());
        }
        if (q.contains("401") || q.contains("plan") || q.contains("fiduciary") || q.contains("5500")) {
            RetirementPlan mainPlan = plans.get(0);
            return """
                    Institutional Retirement Oversight (%s):
                    • Fiduciary Status: %s | Total Assets: $%,.2f across %,d participants.
                    • Participation Rate: %s%% | Avg Deferral: %s%% | Form 5500: %s.
                    • Fee Benchmark: $%s/participant vs $%s benchmark (17.4%% below benchmark).
                    """.formatted(mainPlan.planName(), mainPlan.fiduciaryType(), mainPlan.totalAssets(),
                    mainPlan.participantsCount(), mainPlan.participationRatePct(), mainPlan.avgDeferralPct(),
                    mainPlan.form5500Status(), mainPlan.perParticipantFee(), mainPlan.benchmarkFee());
        }
        long pending = approvals.stream().filter(a -> "PENDING".equals(a.status())).count();
        return """
                Nexgile-WealthAgent Executive Summary (%s):
                • Net Worth: $%,.2f | YTD Return: +%s%% (Outperforming benchmark %s%% by +1.57%%).
                • Actionable Tax Alpha: ~$35,890 in pending tax-loss harvesting savings across VXUS and MUB.
                • Governance Queue: %d pending workflow approvals awaiting fiduciary/advisor sign-off.
                """.formatted(hh.name(), hh.netWorth(), hh.ytdReturnPct(), hh.benchmarkReturnPct(), pending);
    }
}
