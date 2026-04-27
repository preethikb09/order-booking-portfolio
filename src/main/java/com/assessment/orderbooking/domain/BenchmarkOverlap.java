package com.assessment.orderbooking.domain;

import java.util.Locale;

public final class BenchmarkOverlap {

    private final String basket;
    private final double overlapPercentage;

    public BenchmarkOverlap(String basket, double overlapPercentage) {
        this.basket = basket;
        this.overlapPercentage = overlapPercentage;
    }

    public String getBasket() {
        return basket;
    }

    public double getOverlapPercentage() {
        return overlapPercentage;
    }

    public String getFormattedOverlap() {
        return String.format(Locale.ROOT, "%.2f%%", overlapPercentage);
    }
}
