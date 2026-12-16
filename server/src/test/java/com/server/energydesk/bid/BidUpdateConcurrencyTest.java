package com.server.energydesk.bid;


import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.AuctionTestData;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.bid.entity.Bid;
import com.server.energydesk.networkpoint.NetworkPointTestData;
import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.operator.OperatorTestData;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.shipper.ShipperTestData;
import com.server.energydesk.shipper.entity.Shipper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import org.hibernate.StaleObjectStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
class BidUpdateConcurrencyTest {

    @Autowired
    private PlatformTransactionManager transactionManager;

    @PersistenceContext
    private EntityManager entityManager;

    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Test
    void shouldPreventLostUpdatesWhenTwoTransactionsUpdateSameBid()
            throws Exception {

        // Arrange: create and commit a bid before starting the threads.
        UUID bidId = createOpenAuctionWithBid();

        CountDownLatch bothLoaded = new CountDownLatch(2);
        CountDownLatch transactionACommitted = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Transaction A
            Future<Void> transactionA = executor.submit(() -> {
                try {
                    transactionTemplate.execute(status -> {
                        Bid bid = entityManager.find(Bid.class, bidId);

                        bothLoaded.countDown();
                        await(bothLoaded);

                        bid.setBidPrice(new BigDecimal("12.00"));

                        entityManager.flush();

                        return null;
                    });

                    return null;
                } finally {
                    transactionACommitted.countDown();
                }
            });

            // Transaction B
            Future<Void> transactionB = executor.submit(() ->
                    transactionTemplate.execute(status -> {
                        Bid bid = entityManager.find(Bid.class, bidId);

                        bothLoaded.countDown();
                        await(bothLoaded);

                        // Wait until A has committed.
                        await(transactionACommitted);

                        bid.setBidPrice(new BigDecimal("15.00"));

                        // Expected optimistic locking failure.
                        entityManager.flush();

                        return null;
                    })
            );

            // A must complete successfully.
            transactionA.get();

            // B must fail.
            ExecutionException exception = assertThrows(
                    ExecutionException.class,
                    transactionB::get
            );

            assertTrue(hasOptimisticLockException(exception));

            // Verify the final database state.
            transactionTemplate.execute(status -> {
                Bid bid = entityManager.find(Bid.class, bidId);

                assertEquals(
                        new BigDecimal("12.0000"),
                        bid.getBidPrice()
                );

                assertEquals(1L, bid.getVersion());

                return null;
            });

        } finally {
            executor.shutdownNow();
        }
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Test timed out");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private boolean hasOptimisticLockException(Throwable exception) {
        Throwable current = exception;

        while (current != null) {
            if (current instanceof OptimisticLockException
                    || current instanceof ObjectOptimisticLockingFailureException
                    || current instanceof StaleObjectStateException) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

    private UUID createOpenAuctionWithBid() {
        return transactionTemplate.execute(status -> {
            Operator operator = OperatorTestData.defaultOperator().build();
            entityManager.persist(operator);

            NetworkPoint networkPoint = NetworkPointTestData.defaultNetworkPoint()
                    .operator(operator)
                    .build();
            entityManager.persist(networkPoint);

            Auction auction = AuctionTestData.defaultAuction()
                    .networkPoint(networkPoint)
                    .auctionStatus(AuctionStatus.OPEN)
                    .build();
            entityManager.persist(auction);

            Shipper shipper = ShipperTestData.defaultShipper().build();
            entityManager.persist(shipper);

            Bid bid = Bid.builder()
                    .auction(auction)
                    .shipper(shipper)
                    .requiredCapacity(new BigDecimal("100.125"))
                    .bidPrice(new BigDecimal("3.5675"))
                    .build();
            entityManager.persist(bid);
            entityManager.flush();

            return bid.getId();
        });
    }
}

