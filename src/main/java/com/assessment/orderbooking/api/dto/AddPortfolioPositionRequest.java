package com.assessment.orderbooking.api.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public record AddPortfolioPositionRequest(
    @NotBlank String stock,
    @NotBlank String sector,
    @NotNull @Min(1) Integer quantity
) {
}
