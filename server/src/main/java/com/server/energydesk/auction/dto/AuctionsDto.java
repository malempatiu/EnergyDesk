package com.server.energydesk.auction.dto;

import com.server.energydesk.auction.entity.Auction;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Paginated, unsorted list of auctions")
public record AuctionsDto(
    @Schema(description = "Complete auction records included on the current page")
    List<AuctionDetailDto> auctions,
    @Schema(description = "Total number of auctions matching the optional status filter", example = "47")
    Long totalAuctions,
    @Schema(description = "Total number of pages for the normalized page size", example = "5")
    Integer totalPages,
    @Schema(description = "Current zero-based page index", example = "0")
    Integer currentPage,
    @Schema(description = "Whether this is the last available page", example = "false")
    Boolean isLastPage,
    @Schema(description = "Whether this is the first available page", example = "true")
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
