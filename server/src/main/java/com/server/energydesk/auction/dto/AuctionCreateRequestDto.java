package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.validation.ValidAuctionPeriod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@ValidAuctionPeriod
public record AuctionCreateRequestDto(

        @NotBlank(message = "Auction title is required")
        @Size(max = 150, message = "Auction title cannot exceed 150 characters")
        String title,

        @NotNull(message = "Available capacity is required")
        @DecimalMin(
                value = "0.0",
                inclusive = false,
                message = "Available capacity must be greater than zero"
        )
        @Digits(
                integer = 12,
                fraction = 3,
                message = "Available capacity can have at most 12 integer digits and 3 decimal places"
        )
        BigDecimal availableCapacity,

        @NotNull(message = "Minimum bid price is required")
        @DecimalMin(
                value = "0.0",
                inclusive = false,
                message = "Minimum bid price must be greater than zero"
        )
        @Digits(
                integer = 12,
                fraction = 4,
                message = "Minimum bid price can have at most 12 integer digits and 4 decimal places"
        )
        BigDecimal minimumBidPrice,

        @NotNull(message = "Opening time is required")
        Instant openingTime,

        @NotNull(message = "Closing time is required")
        Instant closingTime,

        @NotNull(message = "Capacity start time is required")
        Instant capacityStartTime,

        @NotNull(message = "Capacity end time is required")
        Instant capacityEndTime,

        @NotNull(message = "Network point ID is required")
        UUID networkPointId

) {
}