package com.server.energydesk.auction;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.network.NetworkPointTestData;
import com.server.energydesk.network.repo.NetworkPointRepository;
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
            var response = AuctionControllerIntegrationTest.this.mvc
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
            var response = AuctionControllerIntegrationTest.this.mvc.post()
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

            var response = AuctionControllerIntegrationTest.this.mvc.post()
                    .uri("/api/v1/auctions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(request));

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(auctionRepository.count()).isEqualTo(1);
        }
        @Test
        public void shouldCreateAuctionAndPersistInDatabase() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = networkPointRepository.saveAndFlush(
                    NetworkPointTestData.defaultNetworkPoint().operator(operator).build()
            );
            var request = createRequest(networkPoint.getId());
            
            var response = AuctionControllerIntegrationTest.this.mvc.post()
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
}
