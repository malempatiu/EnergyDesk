package com.server.energydesk.operator.service;

import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.dto.OperatorsDto;

public interface OperatorService {
    OperatorDto createOperator(OperatorCreateRequestDto operatorCreateRequestDto);
    OperatorsDto getOperators(Integer page, Integer size);
}
