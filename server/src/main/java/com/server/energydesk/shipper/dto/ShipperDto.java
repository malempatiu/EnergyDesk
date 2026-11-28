package com.server.energydesk.shipper.dto;

import com.server.energydesk.shipper.entity.Shipper;

import java.time.Instant;
import java.util.UUID;

public record ShipperDto(
        UUID id,
        String companyName,
        String email,
        String address,
        String phone,
        Instant createdAt
) {
    public static ShipperDto from(Shipper shipper) {
        return new ShipperDto(
                shipper.getId(),
                shipper.getCompanyName(),
                shipper.getEmail(),
                shipper.getAddress(),
                shipper.getPhone(),
                shipper.getCreatedAt()
        );
    }
}
