package com.server.energydesk.bid.dto;

import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.bid.entity.Bid;
import com.server.energydesk.shipper.dto.ShipperDto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Complete bid information, including its auction and owning shipper")
public record BidDetailDto(
        @Schema(description = "Unique identifier assigned to the bid", format = "uuid",
                example = "7b4e6f3a-9c21-4d58-b8e1-2f6a8c0d4312")
        UUID id,
        @Schema(description = "Capacity requested by the shipper", type = "number", example = "100.125")
        BigDecimal requiredCapacity,
        @Schema(description = "Price offered by the shipper", type = "number", example = "3.5675")
        BigDecimal bidPrice,
        @Schema(description = "UTC timestamp when the bid was first submitted", type = "string", format = "date-time",
                example = "2026-12-16T10:30:00Z")
        Instant submittedAt,
        @Schema(description = "UTC timestamp when the bid was most recently updated", type = "string", format = "date-time",
                example = "2026-12-16T11:45:00Z")
        Instant updatedAt,
        @Schema(description = "Auction for which this bid was submitted")
        AuctionSummaryDto auction,
        @Schema(description = "Shipper that owns this bid")
        ShipperDto shipper
) {
    public static BidDetailDto from(Bid bid) {
        return new BidDetailDto(
                bid.getId(),
                bid.getRequiredCapacity(),
                bid.getBidPrice(),
                bid.getSubmittedAt(),
                bid.getUpdatedAt(),
                AuctionSummaryDto.from(bid.getAuction()),
                ShipperDto.from(bid.getShipper())
        );
    }
}
