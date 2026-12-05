package com.server.energydesk.bid;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.AuctionTestData;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.bid.dto.BidCreateRequestDto;
import com.server.energydesk.bid.repo.BidRepository;
import com.server.energydesk.network.NetworkPointTestData;
import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.network.repo.NetworkPointRepository;
import com.server.energydesk.operator.OperatorTestData;
import com.server.energydesk.operator.repo.OperatorRepository;
import com.server.energydesk.shipper.ShipperTestData;
import com.server.energydesk.shipper.entity.Shipper;
import com.server.energydesk.shipper.repo.ShipperRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class BidControllerIntegrationTest {
    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private ShipperRepository shipperRepository;

    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @BeforeEach
    void cleanDatabase() {
        bidRepository.deleteAll();
        auctionRepository.deleteAll();
        shipperRepository.deleteAll();
        networkPointRepository.deleteAll();
        operatorRepository.deleteAll();
    }

    @Nested
    @DisplayName("Validate Bids")
    class ValidateBids {
        @Test
        void shouldRejectRequestedCapacityEqualToZero() {
            assertBidRejected(BigDecimal.ZERO, new BigDecimal("3.5675"));
        }

        @Test
        void shouldRejectNegativeRequestedCapacity() {
            assertBidRejected(new BigDecimal("-0.001"), new BigDecimal("3.5675"));
        }

        @Test
        void shouldRejectBidPriceEqualToZero() {
            assertBidRejected(new BigDecimal("100.125"), BigDecimal.ZERO);
        }

        @Test
        void shouldRejectNegativeBidPrice() {
            assertBidRejected(new BigDecimal("100.125"), new BigDecimal("-0.0001"));
        }

        @Test
        void shouldRejectBidPriceBelowAuctionMinimum() {
            assertBidRejected(new BigDecimal("100.125"), new BigDecimal("2.5674"));
        }

        @Test
        void shouldAcceptBidPriceEqualToAuctionMinimum() {
            var auction = createAuction(AuctionStatus.OPEN);
            var shipper = createShipper();

            var response = submitBid(
                    auction.getId(),
                    shipper.getId(),
                    new BigDecimal("100.125"),
                    auction.getMinimumBidPrice()
            );

            assertThat(response).hasStatus(HttpStatus.CREATED);
            assertThat(bidRepository.count()).isEqualTo(1);
        }

        @Test
        void shouldRejectRequestedCapacityAboveAuctionAvailableCapacity() {
            assertBidRejected(new BigDecimal("500.126"), new BigDecimal("3.5675"));
        }

        @Test
        void shouldRejectRequestedCapacityWithMoreThanThreeDecimalPlaces() {
            assertBidRejected(new BigDecimal("100.1234"), new BigDecimal("3.5675"));
        }

        @Test
        void shouldRejectBidPriceWithMoreThanFourDecimalPlaces() {
            assertBidRejected(new BigDecimal("100.125"), new BigDecimal("3.56751"));
        }

        @Test
        void shouldRejectValuesExceedingPermittedIntegerPrecision() {
            var auction = createAuction(AuctionStatus.OPEN);
            var shipper = createShipper();

            var capacityResponse = submitBid(
                    auction.getId(), shipper.getId(), new BigDecimal("1000000000000"), new BigDecimal("3.5675")
            );
            assertThat(capacityResponse).hasStatus(HttpStatus.BAD_REQUEST);

            var priceResponse = submitBid(
                    auction.getId(), shipper.getId(), new BigDecimal("100.125"), new BigDecimal("1000000000000")
            );
            assertThat(priceResponse).hasStatus(HttpStatus.BAD_REQUEST);
            assertThat(bidRepository.count()).isZero();
        }

        @Test
        void shouldAllowTotalRequestedCapacityAcrossBidsToExceedAuctionCapacity() {
            var auction = createAuction(AuctionStatus.OPEN);
            var firstShipper = createShipper();
            var secondShipper = createShipper();

            assertThat(submitBid(
                    auction.getId(), firstShipper.getId(), new BigDecimal("300"), new BigDecimal("3.5675")
            )).hasStatus(HttpStatus.CREATED);
            assertThat(submitBid(
                    auction.getId(), secondShipper.getId(), new BigDecimal("300"), new BigDecimal("3.5675")
            )).hasStatus(HttpStatus.CREATED);

            assertThat(bidRepository.count()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Create Bids")
    class CreateBids {
        @Test
        void shouldSubmitBidForOpenAuction() {
            var auction = createAuction(AuctionStatus.OPEN);
            var shipper = createShipper();

            var response = submitBid(auction.getId(), shipper.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isNotNull();
                        json.assertThat().extractingPath("$.requiredCapacity").isEqualTo(100.125);
                        json.assertThat().extractingPath("$.bidPrice").isEqualTo(3.5675);
                        json.assertThat().extractingPath("$.submittedAt").isNotNull();
                        json.assertThat().extractingPath("$.updatedAt").isNotNull();
                    });

            assertThat(bidRepository.findByAuctionIdAndShipperId(auction.getId(), shipper.getId())).isPresent();
        }

        @Test
        void shouldRejectBidForDraftAuction() {
            assertAuctionStatusRejected(AuctionStatus.DRAFT);
        }

        @Test
        void shouldRejectBidForScheduledAuction() {
            assertAuctionStatusRejected(AuctionStatus.SCHEDULED);
        }

        @Test
        void shouldRejectBidForClosedAuction() {
            assertAuctionStatusRejected(AuctionStatus.CLOSED);
        }

        @Test
        void shouldRejectBidForAllocatedAuction() {
            assertAuctionStatusRejected(AuctionStatus.ALLOCATED);
        }

        @Test
        void shouldRejectBidWhenAuctionDoesNotExist() {
            var shipper = createShipper();

            var response = submitBid(UUID.randomUUID(), shipper.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(404);
            assertThat(bidRepository.count()).isZero();
        }

        @Test
        void shouldRejectBidWhenShipperDoesNotExist() {
            var auction = createAuction(AuctionStatus.OPEN);

            var response = submitBid(auction.getId(), UUID.randomUUID());

            assertThat(response)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(404);
            assertThat(bidRepository.count()).isZero();
        }

        @Test
        void shouldRejectDuplicateBidFromSameShipperForSameAuction() {
            var auction = createAuction(AuctionStatus.OPEN);
            var shipper = createShipper();
            assertThat(submitBid(auction.getId(), shipper.getId())).hasStatus(HttpStatus.CREATED);

            var duplicate = submitBid(auction.getId(), shipper.getId());

            assertThat(duplicate)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);
            assertThat(bidRepository.count()).isEqualTo(1);
        }

        @Test
        void shouldAllowDifferentShippersToBidOnSameAuction() {
            var auction = createAuction(AuctionStatus.OPEN);
            var firstShipper = createShipper();
            var secondShipper = createShipper();

            assertThat(submitBid(auction.getId(), firstShipper.getId())).hasStatus(HttpStatus.CREATED);
            assertThat(submitBid(auction.getId(), secondShipper.getId())).hasStatus(HttpStatus.CREATED);

            assertThat(bidRepository.count()).isEqualTo(2);
        }

        @Test
        void shouldAllowSameShipperToBidOnDifferentAuctions() {
            var shipper = createShipper();
            var firstAuction = createAuction(AuctionStatus.OPEN);
            var secondAuction = createAuction(AuctionStatus.OPEN);

            assertThat(submitBid(firstAuction.getId(), shipper.getId())).hasStatus(HttpStatus.CREATED);
            assertThat(submitBid(secondAuction.getId(), shipper.getId())).hasStatus(HttpStatus.CREATED);

            assertThat(bidRepository.count()).isEqualTo(2);
        }
    }

    private void assertAuctionStatusRejected(AuctionStatus status) {
        var auction = createAuction(status);
        var shipper = createShipper();

        var response = submitBid(auction.getId(), shipper.getId());

        assertThat(response)
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.status").isEqualTo(400);
        assertThat(bidRepository.count()).isZero();
    }

    private void assertBidRejected(BigDecimal requestedCapacity, BigDecimal bidPrice) {
        var auction = createAuction(AuctionStatus.OPEN);
        var shipper = createShipper();

        var response = submitBid(auction.getId(), shipper.getId(), requestedCapacity, bidPrice);

        assertThat(response)
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.status").isEqualTo(400);
        assertThat(bidRepository.count()).isZero();
    }

    private Auction createAuction(AuctionStatus status) {
        var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
        NetworkPoint networkPoint = networkPointRepository.saveAndFlush(
                NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
        );
        return auctionRepository.saveAndFlush(
                AuctionTestData.defaultAuction()
                        .networkPoint(networkPoint)
                        .auctionStatus(status)
                        .build()
        );
    }

    private Shipper createShipper() {
        return shipperRepository.saveAndFlush(ShipperTestData.defaultShipper().build());
    }

    private MockMvcTester.MockMvcRequestBuilder submitBid(UUID auctionId, UUID shipperId) {
        return submitBid(auctionId, shipperId, new BigDecimal("100.125"), new BigDecimal("3.5675"));
    }

    private MockMvcTester.MockMvcRequestBuilder submitBid(
            UUID auctionId,
            UUID shipperId,
            BigDecimal requestedCapacity,
            BigDecimal bidPrice
    ) {
        var request = new BidCreateRequestDto(
                auctionId,
                shipperId,
                requestedCapacity,
                bidPrice
        );
        return mvc.post()
                .uri("/api/v1/bids")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request));
    }
}
