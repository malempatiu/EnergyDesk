package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.validation.ValidAuctionPeriod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Request payload for creating a capacity auction draft")
@ValidAuctionPeriod
public record AuctionCreateRequestDto(

        @Schema(description = "Short business title for the auction", example = "North Germany capacity block Q1 2027",
                minLength = 1, maxLength = 150, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Auction title is required")
        @Size(max = 150, message = "Auction title cannot exceed 150 characters")
        String title,

        @Schema(description = "Capacity offered in the network point's flow unit. Greater than zero, with up to 12 integer digits and 3 decimal places",
                example = "12500.500", minimum = "0.0001", type = "number",
                requiredMode = Schema.RequiredMode.REQUIRED)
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

        @Schema(description = "Lowest acceptable bid price. Greater than zero, with up to 12 integer digits and 4 decimal places",
                example = "1.2500", minimum = "0.0001", type = "number",
                requiredMode = Schema.RequiredMode.REQUIRED)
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

        @Schema(description = "UTC start of the bidding window; must be now or in the future",
                type = "string", format = "date-time", example = "2027-01-15T08:00:00Z",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Opening time is required")
        Instant openingTime,

        @Schema(description = "UTC end of the bidding window; must be after openingTime",
                type = "string", format = "date-time", example = "2027-01-22T18:00:00Z",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Closing time is required")
        Instant closingTime,

        @Schema(description = "UTC start of the period during which allocated capacity can be used",
                type = "string", format = "date-time", example = "2027-02-01T00:00:00Z",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Capacity start time is required")
        Instant capacityStartTime,

        @Schema(description = "UTC end of the period during which allocated capacity can be used",
                type = "string", format = "date-time", example = "2027-05-01T00:00:00Z",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Capacity end time is required")
        Instant capacityEndTime,

        @Schema(description = "ID of an existing ENTRY or EXIT network point where the offered capacity applies",
                format = "uuid", example = "6ba7b810-9dad-11d1-80b4-00c04fd430c8",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Network point ID is required")
        UUID networkPointId

) {
}