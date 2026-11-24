package com.server.energydesk.network.dto;

import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.entity.Operator;
import org.springframework.data.domain.Page;

public record OperatorNetworkPointsDto(
        OperatorDto operator,
        NetworkPointsDto data
) {
    public static OperatorNetworkPointsDto from(Page<NetworkPoint> page, Operator operator) {
        return new OperatorNetworkPointsDto(
                OperatorDto.from(operator),
                NetworkPointsDto.from(page)
        );
    }
}
