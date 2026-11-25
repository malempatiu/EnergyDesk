package com.server.energydesk.auction;

import com.github.javafaker.Faker;
import com.server.energydesk.FakerSingleton;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class AuctionTestData {
    private static final Faker faker = FakerSingleton.getFaker();

    public static Auction.AuctionBuilder defaultAuction() {
        return Auction
                .builder()
                .title(faker.company().name())
                .auctionStatus(AuctionStatus.DRAFT)
                .availableCapacity(new BigDecimal("500.125"))
                .capacityStartTime(Instant.now().plusSeconds(8640))
                .capacityEndTime(Instant.now().plusSeconds(17280))
                .openingTime(Instant.now())
                .closingTime(Instant.now().plusSeconds(360))
                .minimumBidPrice(new BigDecimal("2.5675"));
    }
}
