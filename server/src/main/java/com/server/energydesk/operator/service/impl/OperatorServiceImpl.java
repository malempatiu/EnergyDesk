package com.server.energydesk.operator.service.impl;

import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.entity.Operator;
import com.server.energydesk.operator.repo.OperatorRepository;
import com.server.energydesk.operator.service.OperatorService;
import jakarta.persistence.EntityExistsException;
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
                .country(operatorCreateRequestDto.country())
                .email(operatorCreateRequestDto.email())
                .build();
        var result = operatorRepo.save(operator);
        return new OperatorDto(
                result.getId(),
                result.getCompanyName(),
                result.getEmail(),
                result.getCountry(),
                result.getCreatedAt()
        );
    }
}
