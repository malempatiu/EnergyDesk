package com.server.energydesk.operator.dto;

import com.server.energydesk.operator.entity.Operator;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Paginated list of operators")
public record OperatorsDto(
        @Schema(description = "Operators included in the current page")
        List<OperatorDto> operators,
        @Schema(description = "Total number of operators across all pages", example = "47")
        Long totalOperators,
        @Schema(description = "Total number of available pages", example = "5")
        Integer totalPages,
        @Schema(description = "Current page index (zero-based)", example = "0")
        Integer currentPage,
        @Schema(description = "Whether this is the last page", example = "false")
        Boolean isLastPage,
        @Schema(description = "Whether this is the first page", example = "true")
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
