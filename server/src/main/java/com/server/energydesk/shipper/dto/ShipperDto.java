package com.server.energydesk.shipper.dto;

import com.server.energydesk.shipper.entity.Shipper;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Shipper information returned by the API")
public record ShipperDto(
        @Schema(description = "Unique identifier of the shipper", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,
        @Schema(description = "Registered company name of the shipper", example = "NorthSea Energy Trading GmbH")
        String companyName,
        @Schema(description = "Unique contact email address of the shipper", example = "trading@northsea-energy.de", format = "email")
        String email,
        @Schema(description = "Business address of the shipper", example = "Am Hafen 12, Hamburg, Germany")
        String address,
        @Schema(description = "Contact phone number of the shipper", example = "+494012345678")
        String phone,
        @Schema(description = "Timestamp when the shipper was registered", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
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
