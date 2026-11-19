package com.server.energydesk.operator;

import com.server.energydesk.TestContainersConfig;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class OperatorControllerIntegrationTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private OperatorRepository operatorRepository;

    @BeforeEach
    void cleanDatabase() {
        this.operatorRepository.deleteAll();
    }

    @Nested
    @DisplayName("Create Operators")
    class CreateOperators {
        @Test
        public void shouldReturnValidationErrorDtoWhenInputIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/operators")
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

            assertThat(operatorRepository.count()).isZero();
        }

        @Test
        public void shouldReturnValidationErrorDtoWhenEmailIsInvalid() {
            var response = mvc.post()
                    .uri("/api/v1/operators")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                    {
                          "companyName": "Leipzig Grid Ops",
                          "email": "ops",
                          "country": "DE"
                        }
                    """);

            assertThat(response)
                    .hasStatus(HttpStatus.BAD_REQUEST)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(400);

            assertThat(operatorRepository.count()).isZero();
        }

        @Test
        public void shouldCreateOperatorAndPersistInDatabase() {
            var response = mvc.post()
                    .uri("/api/v1/operators")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                          "companyName": "Leipzig Grid Ops",
                          "email": "ops@leipzig-grid.example",
                          "country": "DE"
                        }
                        """);

            assertThat(response)
                    .hasStatus(HttpStatus.CREATED)
                    .bodyJson()
                    .satisfies(json -> {
                        json.assertThat().extractingPath("$.id").isNotNull();
                        json.assertThat().extractingPath("$.companyName").isEqualTo("Leipzig Grid Ops");
                        json.assertThat().extractingPath("$.email").isEqualTo("ops@leipzig-grid.example");
                        json.assertThat().extractingPath("$.country").isEqualTo("DE");
                        json.assertThat().extractingPath("$.createdAt").isNotNull();
                    });

            assertThat(operatorRepository.findByEmail("ops@leipzig-grid.example")).isPresent();
        }

        @Test
        public void shouldReturnConflictWhenEmailAlreadyExists() {
            String payload = """
                {
                  "companyName": "Leipzig Grid Ops",
                  "email": "ops@leipzig-grid.example",
                  "country": "DE"
                }
                """;

            mvc.post()
                    .uri("/api/v1/operators")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload)
                    .assertThat()
                    .hasStatus(HttpStatus.CREATED);

            var duplicate = mvc.post()
                    .uri("/api/v1/operators")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload);

            assertThat(duplicate)
                    .hasStatus(HttpStatus.CONFLICT)
                    .bodyJson()
                    .extractingPath("$.status").isEqualTo(409);

            assertThat(operatorRepository.count()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Get Operators")
    class GetOperators {
        @Test
        public void shouldReturnOperatorsDto() {
          var operators = OperatorTestData.defaultOperators();
          operatorRepository.saveAll(operators);

          assertThat(operatorRepository.count()).isEqualTo(operators.size());

          mvc.get().uri("/api/v1/operators")
                  .queryParam("page", "0")
                  .queryParam("size", "2")
                  .assertThat()
                  .hasStatus(HttpStatus.OK)
                  .bodyJson()
                  .satisfies(jsonContent -> {
                      jsonContent.assertThat().extractingPath("$.operators.length()").isEqualTo(2);
                      jsonContent.assertThat().extractingPath("$.totalOperators").isEqualTo(operators.size());
                      jsonContent.assertThat().extractingPath("$.totalPages").isEqualTo(5);
                      jsonContent.assertThat().extractingPath("$.currentPage").isEqualTo(0);
                      jsonContent.assertThat().extractingPath("$.isLastPage").isEqualTo(false);
                      jsonContent.assertThat().extractingPath("$.isFirstPage").isEqualTo(true);
                  });
        }
    }
}