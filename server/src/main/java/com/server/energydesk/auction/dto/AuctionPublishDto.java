package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;

import java.time.Instant;
import java.util.UUID;

public record AuctionPublishDto(
        UUID id,
        String title,
        AuctionStatus status,
        Instant openingTime,
        Instant closingTime
) {
    public static AuctionPublishDto from(Auction auction) {
        return new AuctionPublishDto(
                auction.getId(),
                auction.getTitle(),
                auction.getAuctionStatus(),
                auction.getOpeningTime(),
                auction.getClosingTime()
        );
    }
}
