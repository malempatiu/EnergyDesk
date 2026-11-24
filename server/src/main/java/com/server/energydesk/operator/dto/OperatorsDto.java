package com.server.energydesk.operator.dto;

import com.server.energydesk.operator.entity.Operator;
import org.springframework.data.domain.Page;

import java.util.List;

public record OperatorsDto(
        List<OperatorDto> operators,
        Long totalOperators,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
        Boolean isFirstPage
) {
    public static OperatorsDto from(Page<Operator> page) {
        return new OperatorsDto(
                page.stream().map(OperatorDto::from).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
