package com.assessment.orderbooking.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SectorOverlapCalculatorTest {

    private final SectorOverlapCalculator calculator = SectorOverlapCalculator.defaultCalculator();

    @Test
    void shouldReturnHighRiskForTechHeavyPortfolio() {
        SectorOverlapAnalysis analysis = calculator.analyze(List.of("AAPL", "TSLA", "NVDA"));

        assertThat(analysis.getRiskFlag()).isEqualTo(RiskFlag.HIGH);
        assertThat(analysis.getDominantBasket()).isEqualTo("TECH_HEAVY");
        assertThat(analysis.getOverlaps())
            .extracting(BenchmarkOverlap::getFormattedOverlap)
            .containsExactly("75.00%", "0.00%", "50.00%");
    }

    @Test
    void shouldReturnLowRiskAndNoDominantBasketForEmptyPortfolio() {
        SectorOverlapAnalysis analysis = calculator.analyze(List.of());

        assertThat(analysis.getRiskFlag()).isEqualTo(RiskFlag.LOW);
        assertThat(analysis.getDominantBasket()).isNull();
        assertThat(analysis.getOverlaps())
            .extracting(BenchmarkOverlap::getFormattedOverlap)
            .containsExactly("0.00%", "0.00%", "0.00%");
    }
}
