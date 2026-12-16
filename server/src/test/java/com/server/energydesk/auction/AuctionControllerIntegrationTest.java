package com.server.energydesk.auction;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.networkpoint.NetworkPointTestData;
import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import com.server.energydesk.operator.OperatorTestData;
import com.server.energydesk.operator.repo.OperatorRepository;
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
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
public class AuctionControllerIntegrationTest {
    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @BeforeEach
    void cleanDatabase() {
        auctionRepository.deleteAll();
        networkPointRepository.deleteAll();
        operatorRepository.deleteAll();
    }

    private AuctionCreateRequestDto createRequest(UUID networkPointId) {
        return new AuctionCreateRequestDto(
                "Test Auction",
                new BigDecimal("500.125"),
                new BigDecimal("2.5675"),
                Instant.now().plusSeconds(60),
                Instant.now().plusSeconds(360),
                Instant.now().plusSeconds(86400),
                Instant.now().plusSeconds(172800),
                networkPointId
        );
    }

    @Nested
    @DisplayName("Create Auctions")
    class CreateAuctions {
        @Test
        public void shouldReturnValidationError() {
            var response = mvc
                    .post()
                    .uri("/api/v1/auctions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                            jsonMapper.writeValueAsString(
                                    new AuctionCreateRequestDto(
                                            "Test Auction",
                                            new BigDecimal("500.125"),
                                            new BigDecimal("2.5675"),
                                            Instant.now().plusSeconds(60),
                                            Instant.now().plusSeconds(360),
                                            null,
                                            Instant.now().plusSeconds(172800),
                                            UUID.randomUUID()
                                    )
                            )
                    );
            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .satisfies(jsonContent -> {
                        jsonContent.assertThat().extractingPath("$.status").isEqualTo(400);
                    });

            assertThat(auctionRepository.count()).isZero();
        }


        @Test
        public void shouldReturnNotFoundWhenNetworkPointDoesNotExist() {
            var unknownNetworkPointId = UUID.randomUUID();
            var response = mvc.post()
                    .uri("/api/v1/auctions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(createRequest(unknownNetworkPointId)));

            assertThat(response)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(404);

            assertThat(auctionRepository.count()).isZero();
        }

        @Test
        public void shouldReturnBadRequestWhenCapacityPeriodOverlaps() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var request = createRequest(networkPoint.getId());
            auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .auctionStatus(AuctionStatus.SCHEDULED)
                            .networkPoint(networkPoint)
                            .capacityStartTime(request.capacityStartTime())
                            .capacityEndTime(request.capacityEndTime())
                            .build()
            );

            var response = mvc.post()
                    .uri("/api/v1/auctions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(request));

            assertThat(response)
                    .hasStatus(HttpStatus.CONFLICT)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(409);

            assertThat(auctionRepository.count()).isEqualTo(1);
        }
        @Test
        public void shouldCreateAuctionAndPersistInDatabase() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var request = createRequest(networkPoint.getId());
            
            var response = mvc.post()
                    .uri("/api/v1/auctions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(request));

            assertThat(response)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isNotNull();
                        json.assertThat().extractingPath("$.title").isEqualTo(request.title());
                        json.assertThat().extractingPath("$.availableCapacity").isEqualTo(500.125);
                        json.assertThat().extractingPath("$.minimumBidPrice").isEqualTo(2.5675);
                        json.assertThat().extractingPath("$.auctionStatus").isEqualTo("DRAFT");
                        json.assertThat().extractingPath("$.createdAt").isNotNull();
                    });


            assertThat(auctionRepository.count()).isEqualTo(1);
            var auction = auctionRepository.findAll().getFirst();
            assertThat(auction.getTitle()).isEqualTo(request.title());
            assertThat(auction.getAuctionStatus()).isEqualTo(AuctionStatus.DRAFT);
            assertThat(auction.getNetworkPoint().getId()).isEqualTo(networkPoint.getId());
        }
    }

    @Nested
    @DisplayName("Get Auctions")
    class GetAuctions {
        @Test
        public void shouldReturnAuctionsWithPaginationDetails() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction().networkPoint(networkPoint).build()
            );

            var response = mvc.get().uri("/api/v1/auctions");

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.auctions").isNotNull();
                        json.assertThat().extractingPath("$.auctions[0].id").isEqualTo(auction.getId().toString());
                        json.assertThat().extractingPath("$.auctions[0].title").isEqualTo(auction.getTitle());
                        json.assertThat().extractingPath("$.auctions[0].auctionStatus").isEqualTo("DRAFT");
                        json.assertThat().extractingPath("$.auctions[0].networkPoint.id")
                                .isEqualTo(networkPoint.getId().toString());
                        json.assertThat().extractingPath("$.auctions[0].networkPoint.name")
                                .isEqualTo(networkPoint.getName());
                        json.assertThat().extractingPath("$.totalAuctions").isEqualTo(1);
                        json.assertThat().extractingPath("$.totalPages").isEqualTo(1);
                        json.assertThat().extractingPath("$.currentPage").isEqualTo(0);
                        json.assertThat().extractingPath("$.isLastPage").isEqualTo(true);
                        json.assertThat().extractingPath("$.isFirstPage").isEqualTo(true);
                    });
        }

        @Test
        public void shouldFilterAuctionsByStatus() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var draftAuction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .auctionStatus(AuctionStatus.DRAFT)
                            .networkPoint(networkPoint)
                            .build()
            );
            var scheduledAuction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .auctionStatus(AuctionStatus.SCHEDULED)
                            .networkPoint(networkPoint)
                            .build()
            );

            var response = mvc.get().uri("/api/v1/auctions?status=SCHEDULED");

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.auctions").isNotNull();
                        json.assertThat().extractingPath("$.auctions[0].id")
                                .isEqualTo(scheduledAuction.getId().toString());
                        json.assertThat().extractingPath("$.auctions[0].auctionStatus")
                                .isEqualTo("SCHEDULED");
                        json.assertThat().extractingPath("$.totalAuctions").isEqualTo(1);
                        json.assertThat().extractingPath("$.totalPages").isEqualTo(1);
                        json.assertThat().extractingPath("$.currentPage").isEqualTo(0);
                        json.assertThat().extractingPath("$.isLastPage").isEqualTo(true);
                        json.assertThat().extractingPath("$.isFirstPage").isEqualTo(true);
                    });
            assertThat(draftAuction.getAuctionStatus()).isEqualTo(AuctionStatus.DRAFT);
        }
    }

    @Nested
    @DisplayName("Get Auction")
    class GetAuction {
        @Test
        public void shouldReturnAuctionWithAssociatedNetworkPoint() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction().networkPoint(networkPoint).build()
            );

            var response = mvc.get().uri("/api/v1/auctions/{auctionId}", auction.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isEqualTo(auction.getId().toString());
                        json.assertThat().extractingPath("$.title").isEqualTo(auction.getTitle());
                        json.assertThat().extractingPath("$.auctionStatus").isEqualTo("DRAFT");
                        json.assertThat().extractingPath("$.networkPoint.id")
                                .isEqualTo(networkPoint.getId().toString());
                        json.assertThat().extractingPath("$.networkPoint.name").isEqualTo(networkPoint.getName());
                    });
        }

        @Test
        public void shouldReturnNotFoundWhenAuctionDoesNotExist() {
            var unknownAuctionId = UUID.randomUUID();

            var response = mvc.get().uri("/api/v1/auctions/{auctionId}", unknownAuctionId);

            assertThat(response)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(404);
        }
    }

    @Nested
    @DisplayName("Publish Auctions")
    class PublishAuctions {
        private NetworkPoint createNetworkPoint() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            return networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
        }

        @Test
        public void shouldPublishDraftAuctionAsScheduled() {
            var networkPoint = createNetworkPoint();
            var openingTime = Instant.now().plusSeconds(120);
            var closingTime = openingTime.plusSeconds(360);
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .openingTime(openingTime)
                            .closingTime(closingTime)
                            .build()
            );

            var response = mvc.patch()
                    .uri("/api/v1/auctions/{auctionId}/publish", auction.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isEqualTo(auction.getId().toString());
                        json.assertThat().extractingPath("$.title").isEqualTo(auction.getTitle());
                        json.assertThat().extractingPath("$.status").isEqualTo("SCHEDULED");
                        json.assertThat().extractingPath("$.openingTime").isEqualTo(openingTime.toString());
                        json.assertThat().extractingPath("$.closingTime").isEqualTo(closingTime.toString());
                    });

            assertThat(auctionRepository.findById(auction.getId()).orElseThrow().getAuctionStatus())
                    .isEqualTo(AuctionStatus.SCHEDULED);
        }

        @Test
        public void shouldPublishAuctionAsOpenWhenOpeningTimeHasPassedAndClosingTimeIsFuture() {
            var networkPoint = createNetworkPoint();
            var openingTime = Instant.now().minusSeconds(60);
            var closingTime = Instant.now().plusSeconds(360);
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .openingTime(openingTime)
                            .closingTime(closingTime)
                            .build()
            );

            var response = mvc.patch()
                    .uri("/api/v1/auctions/{auctionId}/publish", auction.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.status").isEqualTo("OPEN");
                        json.assertThat().extractingPath("$.openingTime").isEqualTo(openingTime.toString());
                        json.assertThat().extractingPath("$.closingTime").isEqualTo(closingTime.toString());
                    });

            assertThat(auctionRepository.findById(auction.getId()).orElseThrow().getAuctionStatus())
                    .isEqualTo(AuctionStatus.OPEN);
        }

        @Test
        public void shouldIgnoreOverlappingDraftAuctionsWhenPublishing() {
            var networkPoint = createNetworkPoint();
            var openingTime = Instant.now().plusSeconds(120);
            var closingTime = openingTime.plusSeconds(360);
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .openingTime(openingTime)
                            .closingTime(closingTime)
                            .build()
            );
            auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .capacityStartTime(auction.getCapacityStartTime())
                            .capacityEndTime(auction.getCapacityEndTime())
                            .build()
            );

            var response = mvc.patch()
                    .uri("/api/v1/auctions/{auctionId}/publish", auction.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo("SCHEDULED");
        }

        @Test
        public void shouldRejectPublishingWhenAnActiveAuctionOverlaps() {
            var networkPoint = createNetworkPoint();
            var openingTime = Instant.now().plusSeconds(120);
            var closingTime = openingTime.plusSeconds(360);
            var auction = auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .openingTime(openingTime)
                            .closingTime(closingTime)
                            .build()
            );
            auctionRepository.saveAndFlush(
                    AuctionTestData.defaultAuction()
                            .networkPoint(networkPoint)
                            .auctionStatus(AuctionStatus.SCHEDULED)
                            .capacityStartTime(auction.getCapacityStartTime())
                            .capacityEndTime(auction.getCapacityEndTime())
                            .build()
            );

            var response = mvc.patch()
                    .uri("/api/v1/auctions/{auctionId}/publish", auction.getId());

            assertThat(response)
                    .hasStatus(HttpStatus.CONFLICT)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(409);
            assertThat(auctionRepository.findById(auction.getId()).orElseThrow().getAuctionStatus())
                    .isEqualTo(AuctionStatus.DRAFT);
        }

        @Test
        public void shouldReturnNotFoundWhenAuctionDoesNotExist() {
            var response = mvc.patch()
                    .uri("/api/v1/auctions/{auctionId}/publish", UUID.randomUUID());

            assertThat(response)
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(404);
        }
    }
}
