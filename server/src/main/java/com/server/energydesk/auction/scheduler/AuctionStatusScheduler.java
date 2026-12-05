package com.server.energydesk.auction.scheduler;

import com.server.energydesk.auction.service.AuctionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuctionStatusScheduler {

    private final AuctionService auctionService;

    public AuctionStatusScheduler(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @Scheduled(fixedRate = 5000)
    public void updateAuctionStatuses() {
        this.auctionService.updateAuctionStatuses();
    }
}