package com.server.energydesk.operator.service.impl;

import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.dto.OperatorsDto;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.operator.repo.OperatorRepository;
import com.server.energydesk.operator.service.OperatorService;
import jakarta.persistence.EntityExistsException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class OperatorServiceImpl implements OperatorService {
    private final OperatorRepository operatorRepo;

    public OperatorServiceImpl(OperatorRepository operatorRepository) {
        this.operatorRepo = operatorRepository;
    }

    @Override
    public OperatorDto createOperator(OperatorCreateRequestDto operatorCreateRequestDto) {
        if (this.operatorRepo.findByEmail(operatorCreateRequestDto.email()).isPresent()) {
            throw new EntityExistsException("Operator with email " + operatorCreateRequestDto.email() + " already exists");
        }
        var operator = Operator
                .builder()
                .companyName(operatorCreateRequestDto.companyName())
                .address(operatorCreateRequestDto.address())
                .phone(operatorCreateRequestDto.phone())
                .email(operatorCreateRequestDto.email())
                .build();
        var result = this.operatorRepo.save(operator);
        return new OperatorDto(
                result.getId(),
                result.getCompanyName(),
                result.getEmail(),
                result.getAddress(),
                result.getPhone(),
                result.getCreatedAt()
        );
    }

    @Override
    public OperatorsDto getOperators(Integer page, Integer size) {
        var result = this.operatorRepo.findAll(PageRequest.of(page, size));

        var operators = result.stream().map(operator -> {
            return new OperatorDto(
                    operator.getId(),
                    operator.getCompanyName(),
                    operator.getEmail(),
                    operator.getAddress(),
                    operator.getPhone(),
                    operator.getCreatedAt()
            );
        }).toList();

        return new OperatorsDto(
                operators,
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.isLast(),
                result.isFirst()
        );
    }
}
