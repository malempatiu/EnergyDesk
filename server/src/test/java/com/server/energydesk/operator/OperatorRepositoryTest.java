package com.server.energydesk.operator;

import com.server.energydesk.TestContainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestContainersConfig.class)
class OperatorRepositoryTest {

    @Autowired
    OperatorRepository operatorRepo;

    @Autowired
    TestEntityManager entityManager;

    private Operator newOperator(String email) {
        return new Operator(null, "Acme Energy", email, "DE", null, null);
    }

    @Test
    void createsOperator() {
        Operator saved = this.operatorRepo.saveAndFlush(newOperator("info@acme.com"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        this.entityManager.clear();

        Operator operator = this.operatorRepo.findById(saved.getId()).orElseThrow();
        assertThat(operator.getCompanyName()).isEqualTo("Acme Energy");
        assertThat(operator.getEmail()).isEqualTo("info@acme.com");
        assertThat(operator.getCountry()).isEqualTo("DE");
        assertThat(operator.getCreatedAt()).isNotNull();
    }

    @Test
    void rejectsDuplicateEmail() {
        this.operatorRepo.saveAndFlush(newOperator("dup@acme.com"));

        assertThatThrownBy(() -> this.operatorRepo.saveAndFlush(newOperator("dup@acme.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsMissingCompanyName() {
        Operator invalid = new Operator(null, null, "x@acme.com", "DE", null, null);

        assertThatThrownBy(() -> this.operatorRepo.saveAndFlush(invalid))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}