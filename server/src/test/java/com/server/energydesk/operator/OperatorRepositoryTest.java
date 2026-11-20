package com.server.energydesk.operator;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.operator.repo.OperatorRepository;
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
    private OperatorRepository operatorRepo;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void createsOperator() {
        Operator testData = OperatorTestData.defaultOperator().build();
        Operator saved = this.operatorRepo.saveAndFlush(testData);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        this.entityManager.clear();

        Operator found = this.operatorRepo.findById(saved.getId()).orElseThrow();
        assertThat(found.getCompanyName()).isEqualTo(testData.getCompanyName());
        assertThat(found.getEmail()).isEqualTo(testData.getEmail());
        assertThat(found.getAddress()).isEqualTo(testData.getAddress());
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    public void rejectsDuplicateEmail() {
        this.operatorRepo.saveAndFlush(OperatorTestData.defaultOperator().email("duplicate@acme.com").build());

        assertThatThrownBy(() -> this.operatorRepo.saveAndFlush(OperatorTestData.defaultOperator().email("duplicate@acme.com").build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void rejectsMissingCompanyName() {
        assertThatThrownBy(() -> this.operatorRepo.saveAndFlush(OperatorTestData.defaultOperator().companyName(null).build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void rejectsMissingEmail() {
        assertThatThrownBy(() -> this.operatorRepo.saveAndFlush(OperatorTestData.defaultOperator().email(null).build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}