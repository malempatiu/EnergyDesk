package com.server.energydesk.auction;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.networkpoint.NetworkPointTestData;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import com.server.energydesk.operator.OperatorTestData;
import com.server.energydesk.operator.repo.OperatorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestContainersConfig.class)
public class AuctionRepositoryTest {
    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    public void existsOverlappingAuction() {
        var testOperator = OperatorTestData.defaultOperator().build();
        var savedOperator = this.operatorRepository.saveAndFlush(testOperator);
        assertThat(savedOperator).isNotNull();

        var testNetworkPoint = NetworkPointTestData.defaultNetworkPoint().operator(savedOperator).build();
        var savedNetworkPoint = this.networkPointRepository.saveAndFlush(testNetworkPoint);

        var testAuction = AuctionTestData.defaultAuction().auctionStatus(AuctionStatus.SCHEDULED).networkPoint(savedNetworkPoint).build();
        this.auctionRepository.saveAndFlush(testAuction);

        this.testEntityManager.clear();

        var result = this.auctionRepository.existsOverlappingAuction(
                savedNetworkPoint.getId(),
                Instant.now().plusSeconds(86100),
                Instant.now().plusSeconds(86900),
                AuctionStatus.DRAFT
        );

        assertThat(result).isTrue();
    }

    @Test
    public void doesNotExistsOverlappingAuction() {
        var testOperator = OperatorTestData.defaultOperator().build();
        var savedOperator = this.operatorRepository.saveAndFlush(testOperator);
        assertThat(savedOperator).isNotNull();

        var testNetworkPoint = NetworkPointTestData.defaultNetworkPoint().operator(savedOperator).build();
        var savedNetworkPoint = this.networkPointRepository.saveAndFlush(testNetworkPoint);

        var testAuction = AuctionTestData.defaultAuction().auctionStatus(AuctionStatus.SCHEDULED).networkPoint(savedNetworkPoint).build();
        this.auctionRepository.saveAndFlush(testAuction);

        this.testEntityManager.clear();

        var result = this.auctionRepository.existsOverlappingAuction(
                savedNetworkPoint.getId(),
                Instant.now().plusSeconds(86100),
                Instant.now().plusSeconds(86399),
                AuctionStatus.DRAFT
        );

        assertThat(result).isFalse();
    }

    @Test
    public void createAuction() {
        var testOperator = OperatorTestData.defaultOperator().build();
        var savedOperator = this.operatorRepository.saveAndFlush(testOperator);
        assertThat(savedOperator).isNotNull();

        var testNetworkPoint = NetworkPointTestData.defaultNetworkPoint().operator(savedOperator).build();
        var savedNetworkPoint = this.networkPointRepository.saveAndFlush(testNetworkPoint);
        var savedNetworkPointId = savedNetworkPoint.getId();

        var testAuction = AuctionTestData.defaultAuction().networkPoint(savedNetworkPoint).build();
        var savedAuction = this.auctionRepository.saveAndFlush(testAuction);
        var savedAuctionId = savedAuction.getId();

        this.testEntityManager.clear();

        var foundAuction = this.auctionRepository.findById(savedAuctionId).orElseThrow();
        assertThat(foundAuction.getId()).isEqualTo(savedAuctionId);
        assertThat(foundAuction.getTitle()).isEqualTo(testAuction.getTitle());
        assertThat(foundAuction.getAuctionStatus()).isEqualTo(testAuction.getAuctionStatus());
        assertThat(foundAuction.getAvailableCapacity()).isEqualTo(testAuction.getAvailableCapacity());
        assertThat(foundAuction.getCapacityEndTime()).isEqualTo(testAuction.getCapacityEndTime());
        assertThat(foundAuction.getCapacityStartTime()).isEqualTo(testAuction.getCapacityStartTime());
        assertThat(foundAuction.getClosingTime()).isEqualTo(testAuction.getClosingTime());
        assertThat(foundAuction.getOpeningTime()).isEqualTo(testAuction.getOpeningTime());
        assertThat(foundAuction.getNetworkPoint().getId()).isEqualTo(savedNetworkPointId);
    }
}
