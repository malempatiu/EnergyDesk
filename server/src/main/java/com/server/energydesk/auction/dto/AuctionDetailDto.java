package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Complete auction record, including the network point where the capacity is offered")
public record AuctionDetailDto(
        @Schema(description = "Unique auction identifier", format = "uuid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,
        @Schema(description = "Business title of the auction", example = "North Germany capacity block Q1 2027")
        String title,
        @Schema(description = "Capacity offered for booking, expressed in the network point flow unit", example = "12500.500", type = "number")
        BigDecimal availableCapacity,
        @Schema(description = "Minimum allowed bid price", example = "1.2500", type = "number")
        BigDecimal minimumBidPrice,
        @Schema(description = "UTC date and time when bidding opens", type = "string", format = "date-time", example = "2027-01-15T08:00:00Z")
        Instant openingTime,
        @Schema(description = "UTC date and time when bidding closes", type = "string", format = "date-time", example = "2027-01-22T18:00:00Z")
        Instant closingTime,
        @Schema(description = "UTC start of the capacity booking period", type = "string", format = "date-time", example = "2027-02-01T00:00:00Z")
        Instant capacityStartTime,
        @Schema(description = "UTC end of the capacity booking period", type = "string", format = "date-time", example = "2027-05-01T00:00:00Z")
        Instant capacityEndTime,
        @Schema(description = "UTC date and time when the auction was created", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
        Instant createdAt,
        @Schema(description = "UTC date and time of the latest auction state change, or null if it has not changed since creation", type = "string", format = "date-time", example = "2026-12-16T11:45:00Z")
        Instant updatedAt,
        @Schema(description = "Lifecycle state of the auction", example = "OPEN", allowableValues = {"DRAFT", "SCHEDULED", "OPEN", "CLOSED", "ALLOCATED"})
        AuctionStatus auctionStatus,
        @Schema(description = "Network point at which the offered capacity is located")
        AuctionNetworkPointDto networkPoint
) {
    public static AuctionDetailDto from(Auction auction) {
        return new AuctionDetailDto(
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
                auction.getAuctionStatus(),
                AuctionNetworkPointDto.from(auction.getNetworkPoint())
        );
    }
}
