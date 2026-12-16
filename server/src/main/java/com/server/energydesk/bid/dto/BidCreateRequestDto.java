package com.server.energydesk.bid.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Request to submit a shipper's capacity bid for an open auction")
public record BidCreateRequestDto(
        @NotNull(message = "Auction id is required")
        @Schema(description = "Unique identifier of the auction receiving the bid", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED,
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID auctionId,

        @NotNull(message = "Shipper id is required")
        @Schema(description = "Unique identifier of the shipper submitting the bid", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED,
                example = "550e8400-e29b-41d4-a716-446655440000")
        UUID shipperId,

        @NotNull(message = REQUIRED_CAPACITY_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 3, message = "Required capacity can have at most 12 integer digits and 3 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Required capacity must be greater than zero")
        @Schema(description = "Capacity requested by the shipper, in the auction's capacity unit; must be greater than zero, no more than the auction's available capacity, and limited to 12 integer digits plus 3 decimal places",
                type = "number", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.125")
        BigDecimal requestedCapacity,

        @NotNull(message = BID_PRICE_ERROR_MESSAGE)
        @Digits(integer = 12, fraction = 4, message = "Bid price can have at most 12 integer digits and 4 decimal places")
        @DecimalMin(value = "0.0", inclusive = false, message = "Bid price must be greater than zero")
        @Schema(description = "Bid price offered by the shipper; must be greater than zero and at least the auction's minimum bid price, with 12 integer digits plus 4 decimal places",
                type = "number", requiredMode = Schema.RequiredMode.REQUIRED, example = "3.5675")
        BigDecimal bidPrice
) {
        private static final String REQUIRED_CAPACITY_ERROR_MESSAGE = "Required capacity must be greater than zero";
        private static final String BID_PRICE_ERROR_MESSAGE = "Bid price must be greater than zero";
}
