package com.nexgile.wealthagent.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class PortalModels {

    private PortalModels() {}

    public record CalculationDisclosure(
            String asOfDate,
            String method,
            String assumptions,
            String feesAndTaxesNote,
            String uncertaintyAndLimitations,
            boolean advisorReviewed,
            boolean altersBooksOfRecord
    ) {}

    public record Household(
            String id,
            String name,
            String primaryClient,
            String advisorTeam,
            String riskProfile,
            BigDecimal netWorth,
            BigDecimal ytdReturnPct,
            BigDecimal benchmarkReturnPct,
            String asOfDate
    ) {}

    public record Account(
            String id,
            String householdId,
            String accountName,
            String accountType,
            String custodian,
            BigDecimal balance,
            BigDecimal costBasis,
            BigDecimal unrealizedGain,
            String freshnessStatus,
            String lastSyncedAt
    ) {}

    public record Holding(
            String id,
            String accountId,
            String ticker,
            String securityName,
            String assetClass,
            String sector,
            BigDecimal shares,
            BigDecimal marketValue,
            BigDecimal costBasis,
            int esgScore
    ) {}

    public record Goal(
            String id,
            String householdId,
            String title,
            String category,
            BigDecimal targetAmount,
            BigDecimal currentAmount,
            int targetYear,
            String priority,
            String fundingStatus
    ) {}

    public record TaxOpportunity(
            String id,
            String householdId,
            String accountName,
            String ticker,
            String replacementTicker,
            BigDecimal harvestLoss,
            BigDecimal estimatedTaxSavings,
            String washSaleClearDate,
            String status
    ) {}

    public record RetirementPlan(
            String id,
            String planName,
            String sponsorName,
            String fiduciaryType,
            BigDecimal totalAssets,
            int participantsCount,
            BigDecimal participationRatePct,
            BigDecimal avgDeferralPct,
            String ipsStatus,
            String form5500Status,
            BigDecimal perParticipantFee,
            BigDecimal benchmarkFee
    ) {}

    public record ParticipantAccount(
            String id,
            String planId,
            String participantName,
            BigDecimal balance,
            BigDecimal rothPct,
            BigDecimal traditionalPct,
            BigDecimal deferralPct,
            BigDecimal employerMatchPct,
            BigDecimal vestedPct,
            BigDecimal projectedMonthlyIncome,
            int readinessScore
    ) {}

    public record VaultDocument(
            String id,
            String householdId,
            String title,
            String aiCategory,
            String docVersion,
            String sharedWith,
            String signatureStatus,
            String uploadedAt
    ) {}

    public record ApprovalWorkflow(
            String id,
            String itemType,
            String title,
            String requestedBy,
            String impactSummary,
            String status,
            String createdAt
    ) {}

    public record AuditEvent(
            String id,
            String actor,
            String actorRole,
            String actionType,
            String entityRef,
            String details,
            String eventTime
    ) {}

    public record DashboardPayload(
            Household household,
            List<Account> accounts,
            List<Holding> holdings,
            List<Goal> goals,
            List<VaultDocument> documents,
            Map<String, BigDecimal> allocationByAssetClass,
            CalculationDisclosure disclosure
    ) {}

    public record SearchResult(
            String category,
            String id,
            String title,
            String subtitle
    ) {}

    public record AiCopilotRequest(
            String prompt,
            String roleView
    ) {}

    public record AiCopilotResponse(
            String answer,
            String engineMode,
            List<String> referencedEntities,
            CalculationDisclosure disclosure
    ) {}

    public record AgentBriefing(
            String agentId,
            String agentName,
            String assignedModule,
            String status,
            String priority,
            String headline,
            String recommendation,
            String lastRunAt
    ) {}
}
