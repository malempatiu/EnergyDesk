package com.server.energydesk.operator;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.operator.repo.OperatorRepository;
import org.junit.jupiter.api.BeforeEach;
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

    @Test
    public void shouldReturnValidationErrorDtoWhenInputIsInvalid() {
        var response = this.mvc.post()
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

        assertThat(this.operatorRepository.count()).isZero();
    }

    @Test
    public void shouldReturnValidationErrorDtoWhenEmailIsInvalid() {
        var response = this.mvc.post()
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

        assertThat(this.operatorRepository.count()).isZero();
    }

    @Test
    public void shouldCreateOperatorAndPersistInDatabase() {
        var response = this.mvc.post()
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

        assertThat(this.operatorRepository.findByEmail("ops@leipzig-grid.example")).isPresent();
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

        this.mvc.post()
                .uri("/api/v1/operators")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)
                .assertThat()
                .hasStatus(HttpStatus.CREATED);

        var duplicate = this.mvc.post()
                .uri("/api/v1/operators")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload);

        assertThat(duplicate)
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.status").isEqualTo(409);

        assertThat(this.operatorRepository.count()).isEqualTo(1);
    }
}