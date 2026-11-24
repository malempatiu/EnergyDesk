package com.server.energydesk.network.dto;

import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.network.entity.NetworkPointType;
import com.server.energydesk.operator.dto.OperatorDto;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public record NetworkPointDto(
        UUID id,
        String name,
        String country,
        NetworkPointType pointType,
        String typeOfGas,
        String flowUnit,
        Instant createdAt,
        Optional<OperatorDto> operator
) {
    public static NetworkPointDto from(NetworkPoint networkPoint) {
        return new NetworkPointDto(
                networkPoint.getId(),
                networkPoint.getName(),
                networkPoint.getCountry(),
                networkPoint.getPointType(),
                networkPoint.getTypeOfGas(),
                networkPoint.getFlowUnit(),
                networkPoint.getCreatedAt(),
                null
        );
    }

    public static NetworkPointDto fromPage(NetworkPoint networkPoint) {
        var operator =networkPoint.getOperator();
        return new NetworkPointDto(
                networkPoint.getId(),
                networkPoint.getName(),
                networkPoint.getCountry(),
                networkPoint.getPointType(),
                networkPoint.getTypeOfGas(),
                networkPoint.getFlowUnit(),
                networkPoint.getCreatedAt(),
                Optional.of(new OperatorDto(
                        operator.getId(),
                        operator.getCompanyName(),
                        operator.getEmail(),
                        operator.getAddress(),
                        operator.getPhone(),
                        operator.getCreatedAt()
                ))
        );
    }
}
