package com.server.energydesk.network.service;

import com.server.energydesk.network.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.network.dto.NetworkPointDto;

import java.util.UUID;

public interface NetworkPointService {
    NetworkPointDto createNetworkPoint(UUID operatorId, NetworkPointCreateRequestDto networkPointCreateRequestDto);
}
