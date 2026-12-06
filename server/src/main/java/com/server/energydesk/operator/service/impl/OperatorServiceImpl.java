package com.server.energydesk.operator.service.impl;

import com.server.energydesk.common.exception.ResourceAlreadyExistsException;
import com.server.energydesk.common.helpers.PaginationHelper;
import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.dto.OperatorsDto;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.operator.repo.OperatorRepository;
import com.server.energydesk.operator.service.OperatorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperatorServiceImpl implements OperatorService {
    private final OperatorRepository operatorRepo;

    public OperatorServiceImpl(OperatorRepository operatorRepository) {
        this.operatorRepo = operatorRepository;
    }

    @Override
    @Transactional
    public OperatorDto createOperator(OperatorCreateRequestDto operatorCreateRequestDto) {
        if (this.operatorRepo.findByEmail(operatorCreateRequestDto.email()).isPresent()) {
            throw new ResourceAlreadyExistsException("Operator with email " + operatorCreateRequestDto.email() + " already exists");
        }
        var operator = Operator
                .builder()
                .companyName(operatorCreateRequestDto.companyName())
                .address(operatorCreateRequestDto.address())
                .phone(operatorCreateRequestDto.phone())
                .email(operatorCreateRequestDto.email())
                .build();
        var result = this.operatorRepo.save(operator);
        return OperatorDto.from(result);
    }

    @Override
    public OperatorsDto getOperators(Integer page, Integer size) {
        var result = this.operatorRepo.findAll(PaginationHelper.of(page, size));
        return OperatorsDto.from(result);
    }
}
