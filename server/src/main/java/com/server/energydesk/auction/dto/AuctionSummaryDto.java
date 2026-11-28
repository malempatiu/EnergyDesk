package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AuctionSummaryDto(
        UUID id,
        String title,
        BigDecimal availableCapacity,
        BigDecimal minimumBidPrice,
        Instant openingTime,
        Instant closingTime,
        Instant capacityStartTime,
        Instant capacityEndTime,
        Instant createdAt,
        Instant updatedAt,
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
