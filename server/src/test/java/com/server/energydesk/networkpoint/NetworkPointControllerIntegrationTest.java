package com.server.energydesk.networkpoint;

import com.server.energydesk.TestContainersConfig;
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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
public class NetworkPointControllerIntegrationTest {
    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private NetworkPointRepository networkPointRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @BeforeEach
    void cleanDatabase() {
        this.networkPointRepository.deleteAll();
        this.operatorRepository.deleteAll();
    }

    @Nested
    @DisplayName("Create NetworkPoints")
    class CreateNetworkPoints {
        @Test
        public void shouldReturnValidationErrorDtoWhenInputIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/operators/"+ UUID.randomUUID() +"/network-points")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                      "name": ""
                    }
                    """);

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(networkPointRepository.count()).isZero();
        }

        @Test
        public void shouldReturnValidationErrorDtoWhenPointTypeIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/operators/"+ UUID.randomUUID() +"/network-points")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(NetworkPointTestData.defaultNetworkPoint().pointType(null).build()));

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(networkPointRepository.count()).isZero();
        }

        @Test
        public void shouldCreateNetworkPointAndPersistInDatabase() {
            var operator = operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoint = NetworkPointTestData.defaultNetworkPoint().operator(operator).build();
            var response = mvc.post()
                    .uri("/api/v1/operators/" + operator.getId()+"/network-points")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonMapper.writeValueAsString(networkPoint));

            assertThat(response)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isNotNull();
                        json.assertThat().extractingPath("$.name").isEqualTo(networkPoint.getName());
                        json.assertThat().extractingPath("$.country").isEqualTo(networkPoint.getCountry());
                        json.assertThat().extractingPath("$.typeOfGas").isEqualTo(networkPoint.getTypeOfGas());
                        json.assertThat().extractingPath("$.pointType").isEqualTo(networkPoint.getPointType().toString());
                        json.assertThat().extractingPath("$.flowUnit").isEqualTo(networkPoint.getFlowUnit());
                        json.assertThat().extractingPath("$.createdAt").isNotNull();
                    });

            assertThat(networkPointRepository.count()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Get NetworkPoints")
    class GetNetworkPoints {
        @Test
        public void shouldReturnNetworkPointsWithOperator() {
            var operator =  operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoints = NetworkPointTestData.defaultNetworkPoints().stream().peek(point -> point.setOperator(operator)).toList();
            networkPointRepository.saveAll(networkPoints);
            assertThat(networkPointRepository.count()).isEqualTo(networkPoints.size());

            mvc.get().uri("/api/v1/network-points")
                    .queryParam("page", "0")
                    .queryParam("size", "2")
                    .assertThat()
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(jsonContent -> {
                        jsonContent.assertThat().extractingPath("$.networkPoints.length()").isEqualTo(2);
                        jsonContent.assertThat().extractingPath("$.networkPoints[0].operator.id").isEqualTo(operator.getId().toString());
                        jsonContent.assertThat().extractingPath("$.totalNetworkPoints").isEqualTo(networkPoints.size());
                        jsonContent.assertThat().extractingPath("$.totalPages").isEqualTo(5);
                        jsonContent.assertThat().extractingPath("$.currentPage").isEqualTo(0);
                        jsonContent.assertThat().extractingPath("$.isLastPage").isEqualTo(false);
                        jsonContent.assertThat().extractingPath("$.isFirstPage").isEqualTo(true);
                    });
        }

        @Test
        public void shouldReturnOperatorNetworkPoints() {
            var operator =  operatorRepository.saveAndFlush(OperatorTestData.defaultOperator().build());
            var networkPoints = NetworkPointTestData.defaultNetworkPoints().stream().peek(point -> point.setOperator(operator)).toList();
            networkPointRepository.saveAll(networkPoints);
            assertThat(networkPointRepository.count()).isEqualTo(networkPoints.size());

            mvc.get().uri("/api/v1/operators/" + operator.getId()+"/network-points")
                    .queryParam("page", "0")
                    .queryParam("size", "2")
                    .assertThat()
                    .hasStatus(HttpStatus.OK)
                    .bodyJson()
                    .satisfies(jsonContent -> {
                        jsonContent.assertThat().extractingPath("$.operator.id").isEqualTo(operator.getId().toString());
                        jsonContent.assertThat().extractingPath("$.data.networkPoints.length()").isEqualTo(2);
                        jsonContent.assertThat().extractingPath("$.data.totalNetworkPoints").isEqualTo(networkPoints.size());
                        jsonContent.assertThat().extractingPath("$.data.totalPages").isEqualTo(5);
                        jsonContent.assertThat().extractingPath("$.data.currentPage").isEqualTo(0);
                        jsonContent.assertThat().extractingPath("$.data.isLastPage").isEqualTo(false);
                        jsonContent.assertThat().extractingPath("$.data.isFirstPage").isEqualTo(true);
                    });
        }
    }
}
