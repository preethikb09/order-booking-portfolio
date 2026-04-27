package com.assessment.orderbooking.api.dto;

import com.assessment.orderbooking.domain.BenchmarkOverlap;
import com.assessment.orderbooking.domain.RiskFlag;
import com.assessment.orderbooking.domain.SectorOverlapAnalysis;
import java.util.List;

public record SectorOverlapResponse(
    List<OverlapItem> overlaps,
    String dominantBasket,
    RiskFlag riskFlag
) {

    public static SectorOverlapResponse from(SectorOverlapAnalysis analysis) {
        List<OverlapItem> items = analysis.getOverlaps().stream()
            .map(OverlapItem::from)
            .toList();

        return new SectorOverlapResponse(items, analysis.getDominantBasket(), analysis.getRiskFlag());
    }

    public record OverlapItem(String basket, String overlap) {

        private static OverlapItem from(BenchmarkOverlap overlap) {
            return new OverlapItem(overlap.getBasket(), overlap.getFormattedOverlap());
        }
    }
}
