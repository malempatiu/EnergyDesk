package com.server.energydesk.shipper.dto;

import java.util.List;

public record ShippersDto(
        List<ShipperDto> shippers,
        Long totalShippers,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
        Boolean isFirstPage
) {
}
