package com.server.energydesk.networkpoint.service.impl;

import com.server.energydesk.common.exception.ResourceNotFoundException;
import com.server.energydesk.common.helpers.PaginationHelper;
import com.server.energydesk.networkpoint.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.networkpoint.dto.NetworkPointDto;
import com.server.energydesk.networkpoint.dto.NetworkPointsDto;
import com.server.energydesk.networkpoint.dto.OperatorNetworkPointsDto;
import com.server.energydesk.networkpoint.entity.NetworkPoint;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import com.server.energydesk.networkpoint.service.NetworkPointService;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.operator.repo.OperatorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class NetworkPointServiceImpl implements NetworkPointService {
    private static final Logger log = LoggerFactory.getLogger(NetworkPointServiceImpl.class);

    private final NetworkPointRepository networkPointRepo;
    private final OperatorRepository operatorRepo;

    public NetworkPointServiceImpl(NetworkPointRepository networkPointRepo,  OperatorRepository operatorRepo) {
        this.networkPointRepo = networkPointRepo;
        this.operatorRepo = operatorRepo;
    }

    @Override
    @Transactional
    public NetworkPointDto createNetworkPoint(UUID operatorId, NetworkPointCreateRequestDto dto) {
        var operator = this.findOperator(operatorId);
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
        log.info("Network point created: networkPointId={}, operatorId={}", result.getId(), operatorId);
        return NetworkPointDto.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public NetworkPointsDto getNetworkPoints(Integer page, Integer size) {
        var result = this.networkPointRepo.findAllWithOperator(PaginationHelper.of(page, size));
        return NetworkPointsDto.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public OperatorNetworkPointsDto getOperatorNetworkPoints(UUID operatorId, Integer page, Integer size) {
        var operator = this.findOperator(operatorId);
        var result = this.networkPointRepo.findAllByOperatorId(PaginationHelper.of(page, size), operatorId);
        return OperatorNetworkPointsDto.from(result, operator);
    }

    private Operator findOperator(UUID operatorId) {
        return this.operatorRepo.findById(operatorId).orElseThrow(() -> new ResourceNotFoundException("Operator not found!"));
    }
}
