package com.assessment.orderbooking.api.dto;

import com.assessment.orderbooking.persistence.entity.PortfolioPositionEntity;

public record PortfolioPositionResponse(
    String traderId,
    String stock,
    String sector,
    int quantity
) {

    public static PortfolioPositionResponse from(PortfolioPositionEntity position) {
        return new PortfolioPositionResponse(
            position.getTrader().getTraderId(),
            position.getStock(),
            position.getSector(),
            position.getQuantity()
        );
    }
}
