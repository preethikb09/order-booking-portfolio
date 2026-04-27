package com.assessment.orderbooking.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class SectorOverlapCalculator {

    private final LinkedHashMap<String, Set<String>> benchmarkBaskets;

    public SectorOverlapCalculator(Map<String, Set<String>> benchmarkBaskets) {
        this.benchmarkBaskets = benchmarkBaskets.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                    .map(SectorOverlapCalculator::normalize)
                    .collect(Collectors.toCollection(LinkedHashSet::new)),
                (left, right) -> left,
                LinkedHashMap::new
            ));
    }

    public static SectorOverlapCalculator defaultCalculator() {
        LinkedHashMap<String, Set<String>> baskets = new LinkedHashMap<>();
        baskets.put("TECH_HEAVY", Set.of("AAPL", "MSFT", "GOOGL", "TSLA", "NVDA"));
        baskets.put("FINANCE_HEAVY", Set.of("JPM", "GS", "BAC", "MS", "WFC"));
        baskets.put("BALANCED", Set.of("AAPL", "JPM", "XOM", "JNJ", "TSLA"));
        return new SectorOverlapCalculator(baskets);
    }

    public SectorOverlapAnalysis analyze(Collection<String> portfolioStocks) {
        Set<String> normalizedPortfolio = portfolioStocks == null
            ? Set.of()
            : portfolioStocks.stream()
                .filter(Objects::nonNull)
                .map(SectorOverlapCalculator::normalize)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<BenchmarkOverlap> overlaps = new ArrayList<>();
        double highest = 0.0d;
        String dominantBasket = null;

        for (Map.Entry<String, Set<String>> entry : benchmarkBaskets.entrySet()) {
            Set<String> commonStocks = new LinkedHashSet<>(normalizedPortfolio);
            commonStocks.retainAll(entry.getValue());

            double overlap = normalizedPortfolio.isEmpty()
                ? 0.0d
                : (2.0d * commonStocks.size() / (normalizedPortfolio.size() + entry.getValue().size())) * 100.0d;

            overlaps.add(new BenchmarkOverlap(entry.getKey(), overlap));

            if (overlap > highest) {
                highest = overlap;
                dominantBasket = entry.getKey();
            }
        }

        if (highest <= 0.0d) {
            dominantBasket = null;
        }

        return new SectorOverlapAnalysis(overlaps, dominantBasket, resolveRisk(highest));
    }

    private static RiskFlag resolveRisk(double overlap) {
        if (overlap >= 60.0d) {
            return RiskFlag.HIGH;
        }
        if (overlap >= 40.0d) {
            return RiskFlag.MEDIUM;
        }
        return RiskFlag.LOW;
    }

    private static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
