package com.server.energydesk.bid.dto;

import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.bid.entity.Bid;
import com.server.energydesk.shipper.dto.ShipperDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BidDetailDto(
        UUID id,
        BigDecimal requiredCapacity,
        BigDecimal bidPrice,
        Instant submittedAt,
        Instant updatedAt,
        AuctionSummaryDto auction,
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
