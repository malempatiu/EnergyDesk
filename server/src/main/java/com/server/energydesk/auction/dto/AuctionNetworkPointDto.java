package com.server.energydesk.auction.dto;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.entity.NetworkPointType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Network point associated with an auction")
public record AuctionNetworkPointDto(
        @Schema(description = "Unique network point identifier", format = "uuid", example = "6ba7b810-9dad-11d1-80b4-00c04fd430c8")
        UUID id,
        @Schema(description = "Business name or identifier of the network point", example = "Leipzig Entry Terminal")
        String name,
        @Schema(description = "Country where the network point is located", example = "Germany")
        String country,
        @Schema(description = "Network direction: ENTRY accepts gas into the network; EXIT delivers gas out of the network",
                example = "ENTRY", allowableValues = {"ENTRY", "EXIT"})
        NetworkPointType pointType,
        @Schema(description = "Gas quality or market designation handled at the point", example = "H-gas")
        String typeOfGas,
        @Schema(description = "Unit used to report gas flow and auction capacity", example = "kWh/h")
        String flowUnit,
        @Schema(description = "UTC date and time when the network point was registered", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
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
