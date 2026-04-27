package com.assessment.orderbooking.service;

import com.assessment.orderbooking.api.dto.PortfolioPositionResponse;
import com.assessment.orderbooking.api.dto.PortfolioResponse;
import com.assessment.orderbooking.domain.SectorOverlapAnalysis;
import com.assessment.orderbooking.domain.SectorOverlapCalculator;
import com.assessment.orderbooking.persistence.entity.PortfolioPositionEntity;
import com.assessment.orderbooking.persistence.entity.TraderEntity;
import com.assessment.orderbooking.persistence.repository.PortfolioPositionRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortfolioService {

    private final PortfolioPositionRepository portfolioPositionRepository;
    private final TraderService traderService;
    private final SectorOverlapCalculator overlapCalculator;

    public PortfolioService(
        PortfolioPositionRepository portfolioPositionRepository,
        TraderService traderService
    ) {
        this.portfolioPositionRepository = portfolioPositionRepository;
        this.traderService = traderService;
        this.overlapCalculator = SectorOverlapCalculator.defaultCalculator();
    }

    @Transactional
    public PortfolioPositionResponse addPosition(String traderId, String stock, String sector, int quantity) {
        String normalizedTraderId = normalize(traderId);
        String normalizedStock = normalize(stock);
        String normalizedSector = normalize(sector);

        TraderEntity trader = traderService.getOrCreateLocked(normalizedTraderId);
        PortfolioPositionEntity position = portfolioPositionRepository
            .findByTraderIdAndStockForUpdate(normalizedTraderId, normalizedStock)
            .orElse(null);

        if (position == null) {
            position = portfolioPositionRepository.save(
                new PortfolioPositionEntity(trader, normalizedStock, normalizedSector, quantity)
            );
        } else {
            position.addQuantity(quantity);
            position.setSector(normalizedSector);
        }

        return PortfolioPositionResponse.from(position);
    }

    @Transactional(readOnly = true)
    public PortfolioResponse getPortfolio(String traderId) {
        String normalizedTraderId = normalize(traderId);
        List<PortfolioPositionEntity> positions = portfolioPositionRepository.findActiveByTraderId(normalizedTraderId);

        Map<String, Integer> positionsByStock = new LinkedHashMap<>();
        Map<String, Integer> sectorBreakdown = new LinkedHashMap<>();

        for (PortfolioPositionEntity position : positions) {
            positionsByStock.put(position.getStock(), position.getQuantity());
            sectorBreakdown.merge(position.getSector(), position.getQuantity(), Integer::sum);
        }

        return new PortfolioResponse(normalizedTraderId, positionsByStock, sectorBreakdown);
    }

    @Transactional(readOnly = true)
    public SectorOverlapAnalysis getSectorOverlap(String traderId) {
        String normalizedTraderId = normalize(traderId);
        List<String> heldStocks = portfolioPositionRepository.findHeldStocksByTraderId(normalizedTraderId);
        return overlapCalculator.analyze(heldStocks);
    }

    private String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
