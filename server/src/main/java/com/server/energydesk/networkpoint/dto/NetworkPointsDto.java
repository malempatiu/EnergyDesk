package com.server.energydesk.networkpoint.dto;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Paginated list of network points across all operators")
public record NetworkPointsDto(
        @Schema(description = "Network point records included in the current page")
        List<NetworkPointDto> networkPoints,
        @Schema(description = "Total number of network points across all pages", example = "47")
        Long totalNetworkPoints,
        @Schema(description = "Total number of available pages based on the normalized page size", example = "5")
        Integer totalPages,
        @Schema(description = "Current zero-based page index", example = "0")
        Integer currentPage,
        @Schema(description = "Whether this is the last page of the result", example = "false")
        Boolean isLastPage,
        @Schema(description = "Whether this is the first page of the result", example = "true")
        Boolean isFirstPage
) {
    public static NetworkPointsDto from(Page<NetworkPoint> page) {
        return new  NetworkPointsDto(
                page.stream().map(NetworkPointDto::from).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
