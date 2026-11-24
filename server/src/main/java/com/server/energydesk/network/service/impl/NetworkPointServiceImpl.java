package com.server.energydesk.network.service.impl;

import com.server.energydesk.network.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.network.dto.NetworkPointDto;
import com.server.energydesk.network.dto.NetworkPointsDto;
import com.server.energydesk.network.entity.NetworkPoint;
import com.server.energydesk.network.repo.NetworkPointRepository;
import com.server.energydesk.network.service.NetworkPointService;
import com.server.energydesk.operator.repo.OperatorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class NetworkPointServiceImpl implements NetworkPointService {
    private final NetworkPointRepository networkPointRepo;
    private final OperatorRepository operatorRepo;

    public NetworkPointServiceImpl(NetworkPointRepository networkPointRepo,  OperatorRepository operatorRepo) {
        this.networkPointRepo = networkPointRepo;
        this.operatorRepo = operatorRepo;
    }

    @Override
    public NetworkPointDto createNetworkPoint(UUID operatorId, NetworkPointCreateRequestDto dto) {
        var operator = this.operatorRepo.findById(operatorId).orElseThrow(() -> new EntityNotFoundException("Operator not found!"));
        var networkPoint = NetworkPoint
                .builder()
                .name(dto.name())
                .country(dto.country())
                .pointType(dto.pointType())
                .flowUnit(dto.flowUnit())
                .typeOfGas(dto.typeOfGas())
                .operator(operator)
                .build();
        var result = this.networkPointRepo.save(networkPoint);
        return NetworkPointDto.from(result);
    }

    @Override
    public NetworkPointsDto getNetworkPoints(Integer size, Integer page) {
        var result = this.networkPointRepo.findAllWithOperator(PageRequest.of(page, size));
        return NetworkPointsDto.from(result);
    }
}
