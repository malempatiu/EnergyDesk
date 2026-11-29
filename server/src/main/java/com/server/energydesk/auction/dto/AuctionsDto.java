package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import org.springframework.data.domain.Page;

import java.util.List;

public record AuctionsDto(
    List<AuctionDetailDto> auctions,
    Long totalAuctions,
    Integer totalPages,
    Integer currentPage,
    Boolean isLastPage,
    Boolean isFirstPage
) {
    public static AuctionsDto from(Page<Auction>page) {
        return new AuctionsDto(
                page.stream().map(AuctionDetailDto::from).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.isLast(),
                page.isFirst()
        );
    }
}
