package com.server.energydesk.bid.dto;

import com.server.energydesk.bid.entity.Bid;
import org.springframework.data.domain.Page;

import java.util.List;

public record BidsDto(
        List<BidDetailDto> bids,
        Long totalBids,
        Integer totalPages,
        Integer currentPage,
        Boolean isLastPage,
        Boolean isFirstPage
) {
    public static BidsDto from(Page<Bid> page) {
        return new BidsDto(
                page.stream().map(BidDetailDto::from).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
