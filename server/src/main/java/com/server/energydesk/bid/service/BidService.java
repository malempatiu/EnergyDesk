package com.server.energydesk.bid.service;

import com.server.energydesk.bid.dto.BidCreateRequestDto;
import com.server.energydesk.bid.dto.BidSummaryDto;
import com.server.energydesk.bid.dto.BidUpdateRequestDto;
import com.server.energydesk.bid.entity.Bid;

import java.util.UUID;

public interface BidService {
   BidSummaryDto createBid(BidCreateRequestDto dto);
   BidSummaryDto updateBid(
           UUID id,
           UUID shipperId,
           BidUpdateRequestDto dto
   );
}
