package com.server.energydesk.bid.service;

import com.server.energydesk.bid.dto.BidCreateRequestDto;
import com.server.energydesk.bid.dto.BidSummaryDto;

public interface BidService {
   BidSummaryDto createBid(BidCreateRequestDto dto);
}
