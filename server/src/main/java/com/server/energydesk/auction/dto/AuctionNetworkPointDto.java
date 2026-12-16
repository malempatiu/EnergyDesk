package com.server.energydesk.auction.dto;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.entity.NetworkPointType;

import java.time.Instant;
import java.util.UUID;

public record AuctionNetworkPointDto(
        UUID id,
        String name,
        String country,
        NetworkPointType pointType,
        String typeOfGas,
        String flowUnit,
        Instant createdAt
) {
    public static AuctionNetworkPointDto from(NetworkPoint networkPoint) {
        return new AuctionNetworkPointDto(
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
