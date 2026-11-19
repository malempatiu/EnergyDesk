package com.server.energydesk.operator.dto;

import java.util.List;

public record OperatorsDto(
        List<OperatorDto> operators,
        Long totalOperators,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
        Boolean isFirstPage
) {
}
