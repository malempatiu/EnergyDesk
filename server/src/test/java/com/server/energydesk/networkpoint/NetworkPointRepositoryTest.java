package com.server.energydesk.networkpoint;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import com.server.energydesk.operator.repo.OperatorRepository;
import com.server.energydesk.operator.OperatorTestData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestContainersConfig.class)
public class NetworkPointRepositoryTest {
    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private TestEntityManager  testEntityManager;

    @Test
    public void createNetworkPoint() {
        var testOperator = OperatorTestData.defaultOperator().build();
        var savedOperator = this.operatorRepository.saveAndFlush(testOperator);
        var savedOperatorId = savedOperator.getId();
        assertThat(savedOperator).isNotNull();

        var testNetworkPoint = NetworkPointTestData.defaultNetworkPoint().operator(savedOperator).build();
        var savedNetworkPoint = this.networkPointRepository.saveAndFlush(testNetworkPoint);
        var networkPointId = savedNetworkPoint.getId();

        this.testEntityManager.clear();

        var foundNetworkPoint = this.networkPointRepository.findById(networkPointId).orElseThrow();
        assertThat(foundNetworkPoint.getCountry()).isEqualTo(testNetworkPoint.getCountry());
        assertThat(foundNetworkPoint.getPointType()).isEqualTo(testNetworkPoint.getPointType());
        assertThat(foundNetworkPoint.getName()).isEqualTo(testNetworkPoint.getName());
        assertThat(foundNetworkPoint.getFlowUnit()).isEqualTo(testNetworkPoint.getFlowUnit());
        assertThat(foundNetworkPoint.getTypeOfGas()).isEqualTo(testNetworkPoint.getTypeOfGas());
        assertThat(foundNetworkPoint.getOperator().getId()).isEqualTo(savedOperatorId);
    }
}
