package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Result of publishing an auction")
public record AuctionPublishDto(
        @Schema(description = "Unique auction identifier", format = "uuid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,
        @Schema(description = "Business title of the auction", example = "North Germany capacity block Q1 2027")
        String title,
        @Schema(description = "Published lifecycle state: SCHEDULED when bidding opens later, or OPEN when bidding is immediately available",
                example = "SCHEDULED", allowableValues = {"SCHEDULED", "OPEN"})
        AuctionStatus status,
        @Schema(description = "UTC date and time when bidding opens", type = "string", format = "date-time", example = "2027-01-15T08:00:00Z")
        Instant openingTime,
        @Schema(description = "UTC date and time when bidding closes", type = "string", format = "date-time", example = "2027-01-22T18:00:00Z")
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
