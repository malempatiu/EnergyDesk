package com.server.energydesk.bid.dto;

import com.server.energydesk.bid.entity.Bid;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Bid fields returned after successful submission or update")
public record BidSummaryDto(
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
