package com.server.energydesk.networkpoint.dto;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.entity.NetworkPointType;
import com.server.energydesk.operator.dto.OperatorDto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Registered gas network entry or exit point")
public record NetworkPointDto(
        @Schema(description = "Unique identifier of the network point", example = "6ba7b810-9dad-11d1-80b4-00c04fd430c8")
        UUID id,
        @Schema(description = "Business name or identifier of the network point", example = "Leipzig Entry Terminal")
        String name,
        @Schema(description = "Country in which the network point is located", example = "Germany")
        String country,
        @Schema(description = "Point direction: ENTRY accepts gas into the network; EXIT delivers gas out of the network", example = "ENTRY", allowableValues = {"ENTRY", "EXIT"})
        NetworkPointType pointType,
        @Schema(description = "Gas quality or market designation handled at the point", example = "H-gas")
        String typeOfGas,
        @Schema(description = "Unit used to express gas flow capacity at the point", example = "kWh/h")
        String flowUnit,
        @Schema(description = "Timestamp when the network point was registered", type = "string", format = "date-time", example = "2026-12-16T10:30:00Z")
        Instant createdAt,
        @Schema(description = "Operator that owns and operates the network point")
        OperatorDto operator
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
                OperatorDto.from(networkPoint.getOperator())
        );
    }
}
