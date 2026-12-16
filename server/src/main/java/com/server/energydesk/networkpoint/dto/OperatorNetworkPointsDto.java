package com.server.energydesk.networkpoint.dto;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.entity.Operator;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

@Schema(description = "An operator together with its paginated network points")
public record OperatorNetworkPointsDto(
        @Schema(description = "Operator that owns the network points")
        OperatorDto operator,
        @Schema(description = "Paginated network point data for the operator")
        NetworkPointsDto data
) {
    public static OperatorNetworkPointsDto from(Page<NetworkPoint> page, Operator operator) {
        return new OperatorNetworkPointsDto(
                OperatorDto.from(operator),
                NetworkPointsDto.from(page)
        );
    }
}
