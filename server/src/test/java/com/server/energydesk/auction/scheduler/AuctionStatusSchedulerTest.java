package com.server.energydesk.auction.scheduler;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.networkpoint.NetworkPointTestData;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import com.server.energydesk.operator.OperatorTestData;
import com.server.energydesk.operator.repo.OperatorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(TestContainersConfig.class)
class AuctionStatusSchedulerTest {

    @Autowired
    private AuctionStatusScheduler scheduler;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @Test
    void updatesScheduledAuctionToOpenAndThenClosed() throws InterruptedException {
        var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
        var networkPoint = networkPointRepository.saveAndFlush(
                NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
        );
        var now = Instant.now();
        var auction = auctionRepository.saveAndFlush(Auction.builder()
                .title("Scheduler test auction")
                .availableCapacity(BigDecimal.ONE)
                .minimumBidPrice(BigDecimal.ONE)
                .openingTime(now.plusSeconds(2))
                .closingTime(now.plusSeconds(6))
                .capacityStartTime(now.plusSeconds(60))
                .capacityEndTime(now.plusSeconds(120))
                .auctionStatus(AuctionStatus.SCHEDULED)
                .networkPoint(networkPoint)
                .build());

        try {
            assertStatus(auction.getId(), AuctionStatus.SCHEDULED);
            awaitStatus(auction.getId(), AuctionStatus.OPEN);
            awaitStatus(auction.getId(), AuctionStatus.CLOSED);
        } finally {
            auctionRepository.deleteById(auction.getId());
            networkPointRepository.deleteById(networkPoint.getId());
            operatorRepository.deleteById(operator.getId());
        }
    }

    private void awaitStatus(UUID auctionId, AuctionStatus expectedStatus) throws InterruptedException {
        var timeout = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (System.nanoTime() < timeout) {
            scheduler.updateAuctionStatuses();
            if (auctionRepository.findById(auctionId).orElseThrow().getAuctionStatus() == expectedStatus) {
                return;
            }
            Thread.sleep(25);
        }

        assertStatus(auctionId, expectedStatus);
    }

    private void assertStatus(UUID auctionId, AuctionStatus expectedStatus) {
        assertEquals(expectedStatus, auctionRepository.findById(auctionId).orElseThrow().getAuctionStatus());
    }
}
