package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Auction summary returned after creating or retrieving an auction")
public record AuctionSummaryDto(
        @Schema(description = "Unique auction identifier", format = "uuid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,
        @Schema(description = "Business title of the auction", example = "North Germany capacity block Q1 2027")
        String title,
        @Schema(description = "Capacity offered for booking", example = "12500.500", type = "number")
        BigDecimal availableCapacity,
        @Schema(description = "Minimum allowed bid price", example = "1.2500", type = "number")
        BigDecimal minimumBidPrice,
        @Schema(description = "UTC start of the bidding window", type = "string", format = "date-time", example = "2027-01-15T08:00:00Z")
        Instant openingTime,
        @Schema(description = "UTC end of the bidding window", type = "string", format = "date-time", example = "2027-01-22T18:00:00Z")
        Instant closingTime,
        @Schema(description = "UTC start of the capacity booking period", type = "string", format = "date-time", example = "2027-02-01T00:00:00Z")
        Instant capacityStartTime,
        @Schema(description = "UTC end of the capacity booking period", type = "string", format = "date-time", example = "2027-05-01T00:00:00Z")
        Instant capacityEndTime,
        @Schema(description = "UTC date and time when the auction was created", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
        Instant createdAt,
        @Schema(description = "UTC date and time of the latest update, or null if none", type = "string", format = "date-time", example = "2026-12-16T11:45:00Z")
        Instant updatedAt,
        @Schema(description = "Lifecycle state of the auction", example = "DRAFT", allowableValues = {"DRAFT", "SCHEDULED", "OPEN", "CLOSED", "ALLOCATED"})
        AuctionStatus auctionStatus
) {
    public static AuctionSummaryDto from(Auction auction) {
         return new AuctionSummaryDto(
                 auction.getId(),
                 auction.getTitle(),
                 auction.getAvailableCapacity(),
                 auction.getMinimumBidPrice(),
                 auction.getOpeningTime(),
                 auction.getClosingTime(),
                 auction.getCapacityStartTime(),
                 auction.getCapacityEndTime(),
                 auction.getCreatedAt(),
                 auction.getUpdatedAt(),
                 auction.getAuctionStatus()
         );
    }
}
