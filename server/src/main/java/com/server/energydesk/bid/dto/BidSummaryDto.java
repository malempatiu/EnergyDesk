package com.server.energydesk.bid.dto;

import com.server.energydesk.bid.entity.Bid;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BidSummaryDto(
   UUID id,
   BigDecimal requiredCapacity,
   BigDecimal bidPrice,
   Instant submittedAt,
   Instant updatedAt
) {
  public static BidSummaryDto from(Bid bid) {
      return new BidSummaryDto(
              bid.getId(),
              bid.getRequiredCapacity(),
              bid.getBidPrice(),
              bid.getSubmittedAt(),
              bid.getUpdatedAt()
      );
  }
}
