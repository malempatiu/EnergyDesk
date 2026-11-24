package com.server.energydesk.network.dto;

import com.server.energydesk.network.entity.NetworkPoint;
import org.springframework.data.domain.Page;

import java.util.List;

public record NetworkPointsDto(
        List<NetworkPointDto> networkPoints,
        Long totalNetworkPoints,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
        Boolean isFirstPage
) {
    public static NetworkPointsDto from(Page<NetworkPoint> page) {
        return new  NetworkPointsDto(
                page.stream().map(NetworkPointDto::fromPage).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
