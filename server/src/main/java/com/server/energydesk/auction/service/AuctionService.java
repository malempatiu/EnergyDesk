package com.server.energydesk.auction.service;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionDetailDto;
import com.server.energydesk.auction.dto.AuctionPublishDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.dto.AuctionsDto;
import com.server.energydesk.auction.entity.AuctionStatus;

import java.util.UUID;

public interface AuctionService {
   AuctionSummaryDto createAuction(AuctionCreateRequestDto dto);
   AuctionPublishDto publishAuction(UUID auctionId);
   AuctionsDto getAuctions(Integer page, Integer size, AuctionStatus auctionStatus);
   AuctionDetailDto getAuction(UUID auctionId);
   void updateAuctionStatuses();
}
