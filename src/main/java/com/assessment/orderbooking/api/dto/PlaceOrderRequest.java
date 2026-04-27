package com.assessment.orderbooking.api.dto;

import com.assessment.orderbooking.domain.OrderSide;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public record PlaceOrderRequest(
    @NotBlank String traderId,
    @NotBlank String stock,
    @NotBlank String sector,
    @NotNull @Min(1) Integer quantity,
    @NotNull OrderSide side
) {
}
