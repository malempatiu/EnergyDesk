package com.server.energydesk.bid.service;

import com.server.energydesk.bid.dto.BidCreateRequestDto;
import com.server.energydesk.bid.dto.BidDetailDto;
import com.server.energydesk.bid.dto.BidSummaryDto;
import com.server.energydesk.bid.dto.BidUpdateRequestDto;

import java.util.UUID;

public interface BidService {
   BidSummaryDto createBid(BidCreateRequestDto dto);
   BidDetailDto getBid(UUID id);
   BidSummaryDto updateBid(
           UUID id,
           UUID shipperId,
           BidUpdateRequestDto dto
   );
}
