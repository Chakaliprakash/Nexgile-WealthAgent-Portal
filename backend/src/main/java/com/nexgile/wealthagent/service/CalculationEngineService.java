package com.nexgile.wealthagent.service;

import com.nexgile.wealthagent.model.PortalModels.CalculationDisclosure;
import com.nexgile.wealthagent.model.PortalModels.Household;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class CalculationEngineService {

    public record MonteCarloPoint(int year, BigDecimal p10, BigDecimal p50, BigDecimal p90) {}
    public record StressScenario(String name, String shockDesc, BigDecimal impactPct, BigDecimal projectedValue) {}
    public record RebalanceTrade(String ticker, String action, BigDecimal amount, String rationale, BigDecimal estTaxImpact) {}

    public List<MonteCarloPoint> runMonteCarlo(Household hh, int years, double annualContribution) {
        double base = hh.netWorth().doubleValue();
        return java.util.stream.IntStream.rangeClosed(0, years)
                .mapToObj(y -> {
                    double p10 = base * Math.pow(1.032, y) + annualContribution * y * 0.9;
                    double p50 = base * Math.pow(1.074, y) + annualContribution * y * 1.15;
                    double p90 = base * Math.pow(1.118, y) + annualContribution * y * 1.45;
                    return new MonteCarloPoint(
                            2026 + y,
                            BigDecimal.valueOf(p10).setScale(0, RoundingMode.HALF_UP),
                            BigDecimal.valueOf(p50).setScale(0, RoundingMode.HALF_UP),
                            BigDecimal.valueOf(p90).setScale(0, RoundingMode.HALF_UP)
                    );
                })
                .toList();
    }

    public List<StressScenario> runStressTests(Household hh) {
        double nw = hh.netWorth().doubleValue();
        return List.of(
                new StressScenario("2008 Global Financial Crisis", "-38% Equity / +4% Treasury", BigDecimal.valueOf(-21.4), BigDecimal.valueOf(nw * 0.786).setScale(0, RoundingMode.HALF_UP)),
                new StressScenario("1970s Stagflation Shock", "High CPI + Rising Rates (-18%)", BigDecimal.valueOf(-14.2), BigDecimal.valueOf(nw * 0.858).setScale(0, RoundingMode.HALF_UP)),
                new StressScenario("2022 Rate-Hike Correction", "Growth Equity -25% / Bond -12%", BigDecimal.valueOf(-16.8), BigDecimal.valueOf(nw * 0.832).setScale(0, RoundingMode.HALF_UP))
        );
    }

    public List<RebalanceTrade> generateRebalancePreview() {
        return List.of(
                new RebalanceTrade("VTI", "TRIM", new BigDecimal("185000"), "US Equity +2.4% above 55% strategic band", new BigDecimal("11400")),
                new RebalanceTrade("VXUS", "HARVEST_SWAP", new BigDecimal("124850"), "Tax-aware swap to IXUS within wash-sale rules", new BigDecimal("-22755")),
                new RebalanceTrade("MUB", "BUY", new BigDecimal("309850"), "Restore tax-exempt fixed income target weight", BigDecimal.ZERO)
        );
    }

    public Map<String, Object> calculateRmdAndRoth(BigDecimal iraBalance, int age) {
        double divisor = Math.max(10.0, 27.4 - Math.max(0, age - 73) * 0.9);
        BigDecimal rmd = age >= 73
                ? iraBalance.divide(BigDecimal.valueOf(divisor), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal optimalRothConversion = new BigDecimal("120000");
        BigDecimal estTaxOnConversion = optimalRothConversion.multiply(new BigDecimal("0.24")).setScale(2, RoundingMode.HALF_UP);

        return Map.of(
                "age", age,
                "iraBalance", iraBalance,
                "requiredMinimumDistribution", rmd,
                "suggestedRothConversion", optimalRothConversion,
                "estimatedConversionTax24Pct", estTaxOnConversion,
                "disclosure", new CalculationDisclosure(
                        "2026-12-23",
                        "IRS Uniform Lifetime Table & 24% Marginal Bracket Projection",
                        "Assumes no inherited IRA rules; Roth conversion fills 24% federal bracket.",
                        "State income taxes excluded from federal bracket estimate.",
                        "Projections are estimates and do not alter custodian books of record.",
                        true,
                        false
                )
        );
    }
}
