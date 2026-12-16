package com.server.energydesk.bid.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Request to replace a bid's requested capacity and price while the auction remains open")
public record BidUpdateRequestDto(
        @NotNull(message = REQUIRED_CAPACITY_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 3, message = "Required capacity can have at most 12 integer digits and 3 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Required capacity must be greater than zero")
        @Schema(description = "Updated capacity requested by the shipper; must be greater than zero, no more than the auction's available capacity, and limited to 12 integer digits plus 3 decimal places",
                type = "number", requiredMode = Schema.RequiredMode.REQUIRED, example = "125.500")
        BigDecimal requestedCapacity,

        @NotNull(message = BID_PRICE_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 4, message = "Bid price can have at most 12 integer digits and 4 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Bid price must be greater than zero")
        @Schema(description = "Updated bid price; must be greater than zero and at least the auction's minimum bid price, with 12 integer digits plus 4 decimal places",
                type = "number", requiredMode = Schema.RequiredMode.REQUIRED, example = "3.7500")
        BigDecimal bidPrice
) {
        private static final String REQUIRED_CAPACITY_ERROR_MESSAGE = "Required capacity must be greater than zero";
        private static final String BID_PRICE_ERROR_MESSAGE = "Bid price must be greater than zero";
}
