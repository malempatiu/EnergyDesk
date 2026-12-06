package com.server.energydesk.bid.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record BidCreateRequestDto(
        @NotNull(message = "Auction id is required")
        UUID auctionId,

        @NotNull(message = "Shipper id is required")
        UUID shipperId,

        @NotNull(message = REQUIRED_CAPACITY_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 3, message = "Required capacity can have at most 12 integer digits and 3 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Required capacity must be greater than zero")
        BigDecimal requestedCapacity,

        @NotNull(message = BID_PRICE_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 4, message = "Bid price can have at most 12 integer digits and 4 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Bid price must be greater than zero")
        BigDecimal bidPrice
) {
        private static final String REQUIRED_CAPACITY_ERROR_MESSAGE = "Required capacity must be greater than zero";
        private static final String BID_PRICE_ERROR_MESSAGE = "Bid price must be greater than zero";
}
