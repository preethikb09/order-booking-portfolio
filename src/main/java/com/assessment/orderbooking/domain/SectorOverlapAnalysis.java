package com.assessment.orderbooking.domain;

import java.util.List;

public final class SectorOverlapAnalysis {

    private final List<BenchmarkOverlap> overlaps;
    private final String dominantBasket;
    private final RiskFlag riskFlag;

    public SectorOverlapAnalysis(List<BenchmarkOverlap> overlaps, String dominantBasket, RiskFlag riskFlag) {
        this.overlaps = List.copyOf(overlaps);
        this.dominantBasket = dominantBasket;
        this.riskFlag = riskFlag;
    }

    public List<BenchmarkOverlap> getOverlaps() {
        return overlaps;
    }

    public String getDominantBasket() {
        return dominantBasket;
    }

    public RiskFlag getRiskFlag() {
        return riskFlag;
    }
}
