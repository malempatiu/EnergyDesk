package com.server.energydesk.operator.dto;

import com.server.energydesk.operator.entity.Operator;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Operator information returned by the API")
public record OperatorDto(
        @Schema(description = "Unique identifier of the operator", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,
        @Schema(description = "Operator company name", example = "GTN GmbH")
        String companyName,
        @Schema(description = "Operator contact email", example = "info@gtn.de")
        String email,
        @Schema(description = "Operator business address", example = "Hauptstraße 15, Leipzig, Germany")
        String address,
        @Schema(description = "Operator contact phone number", example = "+49301234567")
        String phone,
        @Schema(description = "Timestamp when the operator was registered", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
        Instant createdAt
) {
    public static OperatorDto from(Operator operator) {
        return new OperatorDto(
                operator.getId(),
                operator.getCompanyName(),
                operator.getEmail(),
                operator.getAddress(),
                operator.getPhone(),
                operator.getCreatedAt()
        );
    }
}
