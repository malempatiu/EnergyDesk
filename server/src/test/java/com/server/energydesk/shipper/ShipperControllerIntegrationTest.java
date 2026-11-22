package com.server.energydesk.shipper;

import com.server.energydesk.TestContainersConfig;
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
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class ShipperControllerIntegrationTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private ShipperRepository shipperRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        this.shipperRepository.deleteAll();
    }

    @Nested
    @DisplayName("Create Shippers")
    class CreateShippers {
        @Test
        public void shouldReturnValidationErrorDtoWhenInputIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/shippers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                      "companyName": ""
                    }
                    """);

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(shipperRepository.count()).isZero();
        }

        @Test
        public void shouldReturnValidationErrorDtoWhenEmailIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/shippers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(ShipperTestData.defaultShipper().email(null).build()));

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(shipperRepository.count()).isZero();
        }

        @Test
        public void shouldCreateShipperAndPersistInDatabase() {
            var shipper = ShipperTestData.defaultShipper().build();
            var response = mvc.post()
                    .uri("/api/v1/shippers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(shipper));

            assertThat(response)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isNotNull();
                        json.assertThat().extractingPath("$.companyName").isEqualTo(shipper.getCompanyName());
                        json.assertThat().extractingPath("$.email").isEqualTo(shipper.getEmail());
                        json.assertThat().extractingPath("$.address").isEqualTo(shipper.getAddress());
                        json.assertThat().extractingPath("$.phone").isEqualTo(shipper.getPhone());
                        json.assertThat().extractingPath("$.createdAt").isNotNull();
                    });

            assertThat(shipperRepository.findByEmail(shipper.getEmail())).isPresent();
        }

        @Test
        public void shouldReturnConflictWhenEmailAlreadyExists() {
            var shipper = ShipperTestData.defaultShipper().build();

            mvc.post()
                    .uri("/api/v1/shippers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(shipper))
                    .assertThat()
                    .hasStatus(HttpStatus.CREATED);

            var duplicate = mvc.post()
                    .uri("/api/v1/shippers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(shipper));

            assertThat(duplicate)
                    .hasStatus(HttpStatus.CONFLICT)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(409);

            assertThat(shipperRepository.count()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Get Shippers")
    class GetShippers {
        @Test
        public void shouldReturnShippersDto() {
          var shippers = ShipperTestData.defaultShippers();
          shipperRepository.saveAll(shippers);

          assertThat(shipperRepository.count()).isEqualTo(shippers.size());

          mvc.get().uri("/api/v1/shippers")
                  .queryParam("page", "0")
                  .queryParam("size", "2")
                  .assertThat()
                  .hasStatus(HttpStatus.OK)
                  .bodyJson()
                  .satisfies(jsonContent -> {
                      jsonContent.assertThat().extractingPath("$.shippers.length()").isEqualTo(2);
                      jsonContent.assertThat().extractingPath("$.totalShippers").isEqualTo(shippers.size());
                      jsonContent.assertThat().extractingPath("$.totalPages").isEqualTo(5);
                      jsonContent.assertThat().extractingPath("$.currentPage").isEqualTo(0);
                      jsonContent.assertThat().extractingPath("$.isLastPage").isEqualTo(false);
                      jsonContent.assertThat().extractingPath("$.isFirstPage").isEqualTo(true);
                  });
        }
    }
}