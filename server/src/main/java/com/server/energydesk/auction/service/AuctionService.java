package com.server.energydesk.auction.service;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;

public interface AuctionService {
   AuctionSummaryDto createAuction(AuctionCreateRequestDto dto);
}
