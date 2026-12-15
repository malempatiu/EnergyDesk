package com.server.energydesk.bid.service;

import com.server.energydesk.bid.dto.*;

import java.util.UUID;

public interface BidService {
   BidSummaryDto createBid(BidCreateRequestDto dto);
   BidDetailDto getBid(UUID id);
   BidSummaryDto updateBid(
           UUID id,
           UUID shipperId,
           BidUpdateRequestDto dto
   );
   BidsDto getBids(Integer page, Integer size);
}
