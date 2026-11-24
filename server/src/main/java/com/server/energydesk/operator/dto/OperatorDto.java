package com.server.energydesk.operator.dto;

import com.server.energydesk.operator.entity.Operator;

import java.time.Instant;
import java.util.UUID;

public record OperatorDto(
        UUID id,
        String companyName,
        String email,
        String address,
        String phone,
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
