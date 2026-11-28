package com.server.energydesk.shipper.dto;

import com.server.energydesk.shipper.entity.Shipper;
import org.springframework.data.domain.Page;

import java.util.List;

public record ShippersDto(
        List<ShipperDto> shippers,
        Long totalShippers,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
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
