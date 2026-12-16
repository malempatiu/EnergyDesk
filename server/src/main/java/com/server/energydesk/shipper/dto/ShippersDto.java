package com.server.energydesk.shipper.dto;

import com.server.energydesk.shipper.entity.Shipper;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Paginated, unsorted list of registered shippers")
public record ShippersDto(
        @Schema(description = "Shipper records included in the current page")
        List<ShipperDto> shippers,
        @Schema(description = "Total number of registered shippers across all pages", example = "47")
        Long totalShippers,
        @Schema(description = "Total number of available pages based on the requested normalized page size", example = "5")
        Integer totalPages,
        @Schema(description = "Current zero-based page index", example = "0")
        Integer currentPage,
        @Schema(description = "Whether this is the last page of the result", example = "false")
        Boolean isLastPage,
        @Schema(description = "Whether this is the first page of the result", example = "true")
        Boolean isFirstPage
) {
    public static ShippersDto from(Page<Shipper> page) {
        return new ShippersDto(
                page.stream().map(ShipperDto::from).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
