package com.server.energydesk.auction.scheduler;

import com.server.energydesk.auction.service.AuctionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuctionStatusScheduler {
    private static final Logger log = LoggerFactory.getLogger(AuctionStatusScheduler.class);

    private final AuctionService auctionService;

    public AuctionStatusScheduler(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @Scheduled(fixedRate = 5000)
    public void updateAuctionStatuses() {
        try {
            this.auctionService.updateAuctionStatuses();
        } catch (RuntimeException ex) {
            log.error("Failed to update auction statuses", ex);
            throw ex;
        }
    }
}