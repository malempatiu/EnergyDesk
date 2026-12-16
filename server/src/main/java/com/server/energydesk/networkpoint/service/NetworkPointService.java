package com.server.energydesk.networkpoint.service;

import com.server.energydesk.networkpoint.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.networkpoint.dto.NetworkPointDto;
import com.server.energydesk.networkpoint.dto.NetworkPointsDto;
import com.server.energydesk.networkpoint.dto.OperatorNetworkPointsDto;

import java.util.UUID;

public interface NetworkPointService {
    NetworkPointDto createNetworkPoint(UUID operatorId, NetworkPointCreateRequestDto networkPointCreateRequestDto);
    NetworkPointsDto getNetworkPoints(Integer page, Integer size);
    OperatorNetworkPointsDto getOperatorNetworkPoints(UUID operatorId, Integer page, Integer size);
}
