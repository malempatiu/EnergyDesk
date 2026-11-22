package com.server.energydesk.shipper.repo;

import com.server.energydesk.shipper.entity.Shipper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipperRepository extends JpaRepository<Shipper, UUID> {
    Optional<Shipper> findByEmail(String email);
}
