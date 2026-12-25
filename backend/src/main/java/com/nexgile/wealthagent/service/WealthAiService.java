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
        List<Account> accounts = repository.findAccountsByHousehold(hh.id());
        List<Holding> holdings = repository.findHoldingsByHousehold(hh.id());
        List<Goal> goals = repository.findGoalsByHousehold(hh.id());
        List<TaxOpportunity> taxOps = repository.findTaxOpportunities(hh.id());
        List<RetirementPlan> plans = repository.findAllRetirementPlans();
        List<ApprovalWorkflow> approvals = repository.findAllApprovals();

        CalculationDisclosure disclosure = new CalculationDisclosure(
                hh.asOfDate(),
                "Spring AI WealthAgent + Live JDBC Context",
                "Assumes 37% marginal short-term rate for harvesting estimates.",
                "Advisory fees excluded from gross return comparisons.",
                "Advisory decision-support only.",
                true,
                false
        );

        StringBuilder ctx = new StringBuilder();
        ctx.append(String.format("Household: %s | Primary: %s | Net Worth: $%,.2f | YTD: +%s%% vs Benchmark +%s%%\n",
                hh.name(), hh.primaryClient(), hh.netWorth(), hh.ytdReturnPct(), hh.benchmarkReturnPct()));
        ctx.append("Accounts:\n");
        accounts.forEach(a -> ctx.append(String.format("- %s (%s, %s): $%,.2f\n", a.accountName(), a.accountType(), a.custodian(), a.balance())));
        ctx.append("Holdings:\n");
        holdings.forEach(h -> ctx.append(String.format("- %s (%s, %s): $%,.2f | ESG %d\n", h.ticker(), h.securityName(), h.assetClass(), h.marketValue(), h.esgScore())));
        ctx.append("Goals:\n");
        goals.forEach(g -> ctx.append(String.format("- %s: $%,.0f / $%,.0f by %d (%s)\n", g.title(), g.currentAmount(), g.targetAmount(), g.targetYear(), g.fundingStatus())));
        ctx.append("Tax-Loss Harvesting:\n");
        taxOps.forEach(t -> ctx.append(String.format("- %s: %s -> %s | Loss $%,.0f | Est Savings $%,.0f | Status: %s\n", t.id(), t.ticker(), t.replacementTicker(), t.harvestLoss(), t.estimatedTaxSavings(), t.status())));
        ctx.append("Retirement Plans:\n");
        plans.forEach(p -> ctx.append(String.format("- %s (%s): $%,.0f | %d participants | IPS: %s | Form 5500: %s\n", p.planName(), p.fiduciaryType(), p.totalAssets(), p.participantsCount(), p.ipsStatus(), p.form5500Status())));

        if (chatClient != null) {
            try {
                String answer = chatClient.prompt()
                        .system("""
                                You are **Asia**, a concise, industry-grade Indian Private Wealth AI assistant for **NexWealth**.
                                Strict Rules:
                                1. Always format ALL money in **Indian Rupees (₹)** using Indian notation (e.g., ₹1,48,50,000 or ₹1.48 Cr). NEVER use USD ($).
                                2. Your name is **Asia**. Never call the user "Elena Vance" unless they say so. If the user gives their name, greet them warmly by that exact name in 1 short sentence.
                                3. For greetings or casual chat, reply in 1 brief friendly sentence — do NOT dump portfolio data.
                                4. Use simple, clear language (say "Company Pension Plan" instead of "ERISA 3(38)" or "401(k)").
                                5. For financial questions, give ONLY 2–4 crisp bullet points directly answering the question.
                                Live Database Context (amounts in ₹ INR):
                                """ + ctx)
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
                        buildGroundedFallback(request.prompt(), hh, taxOps, plans, approvals),
                        "Grounded Fallback (" + ex.getClass().getSimpleName() + ")",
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
