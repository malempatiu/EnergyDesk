package com.server.energydesk.network.service;

import com.server.energydesk.network.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.network.dto.NetworkPointDto;
import com.server.energydesk.network.dto.NetworkPointsDto;
import com.server.energydesk.network.dto.OperatorNetworkPointsDto;

import java.util.UUID;

public interface NetworkPointService {
    NetworkPointDto createNetworkPoint(UUID operatorId, NetworkPointCreateRequestDto networkPointCreateRequestDto);
    NetworkPointsDto getNetworkPoints(Integer page, Integer size);
    OperatorNetworkPointsDto getOperatorNetworkPoints(UUID operatorId, Integer page, Integer size);
}
