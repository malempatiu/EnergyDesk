package com.server.energydesk.shipper;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ShipperRepository extends JpaRepository<Shipper, UUID> {
}
