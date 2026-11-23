package com.server.energydesk.network.dto;

import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.network.entity.NetworkPointType;

import java.time.Instant;
import java.util.UUID;

public record NetworkPointDto(
        UUID id,
        String name,
        String country,
        NetworkPointType pointType,
        String typeOfGas,
        String flowUnit,
        Instant createdAt
) {
    public static NetworkPointDto from(NetworkPoint networkPoint) {
        return new NetworkPointDto(
                networkPoint.getId(),
                networkPoint.getName(),
                networkPoint.getCountry(),
                networkPoint.getPointType(),
                networkPoint.getTypeOfGas(),
                networkPoint.getFlowUnit(),
                networkPoint.getCreatedAt()
        );
    }
}
