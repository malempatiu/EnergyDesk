package com.server.energydesk.shipper;

import com.server.energydesk.TestContainersConfig;
import com.server.energydesk.shipper.repo.ShipperRepository;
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
public class ShipperRepositoryTest {
    @Autowired
    private ShipperRepository shipperRepo;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    public void createShipper() {
        var testShipper = ShipperTestData.defaultShipper().build();

        var saved = this.shipperRepo.saveAndFlush(testShipper);
        assertThat(saved.getId()).isNotNull();

        this.testEntityManager.clear();

        var found = this.shipperRepo.findById(saved.getId()).orElseThrow();
        assertThat(found.getCompanyName()).isEqualTo(testShipper.getCompanyName());
        assertThat(found.getEmail()).isEqualTo(testShipper.getEmail());
        assertThat(found.getAddress()).isEqualTo(testShipper.getAddress());
        assertThat(found.getPhone()).isEqualTo(testShipper.getPhone());
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    public void rejectsDuplicateEmail() {
        this.shipperRepo.saveAndFlush(ShipperTestData.defaultShipper().email("duplicate@gasmove.com").build());

        assertThatThrownBy(() -> this.shipperRepo.saveAndFlush(ShipperTestData.defaultShipper().email("duplicate@gasmove.com").build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void rejectsMissingCompanyName() {
        assertThatThrownBy(() -> this.shipperRepo.saveAndFlush(ShipperTestData.defaultShipper().companyName(null).build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void rejectsMissingEmail() {
        assertThatThrownBy(() -> this.shipperRepo.saveAndFlush(ShipperTestData.defaultShipper().email(null).build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
