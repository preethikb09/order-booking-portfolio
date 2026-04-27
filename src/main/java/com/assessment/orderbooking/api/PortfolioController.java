package com.assessment.orderbooking.api;

import com.assessment.orderbooking.api.dto.AddPortfolioPositionRequest;
import com.assessment.orderbooking.api.dto.PortfolioPositionResponse;
import com.assessment.orderbooking.api.dto.PortfolioResponse;
import com.assessment.orderbooking.api.dto.SectorOverlapResponse;
import com.assessment.orderbooking.service.PortfolioService;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/traders/{traderId}")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping("/portfolio/positions")
    public ResponseEntity<PortfolioPositionResponse> addPosition(
        @PathVariable String traderId,
        @Valid @RequestBody AddPortfolioPositionRequest request
    ) {
        PortfolioPositionResponse response = portfolioService.addPosition(
            traderId,
            request.stock(),
            request.sector(),
            request.quantity()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/portfolio")
    public PortfolioResponse getPortfolio(@PathVariable String traderId) {
        return portfolioService.getPortfolio(traderId);
    }

    @GetMapping("/sector-overlap")
    public SectorOverlapResponse getSectorOverlap(@PathVariable String traderId) {
        return SectorOverlapResponse.from(portfolioService.getSectorOverlap(traderId));
    }
}
