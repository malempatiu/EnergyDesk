package com.server.energydesk.bid.dto;

import com.server.energydesk.bid.entity.Bid;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "A page of bids and the pagination metadata for the result")
public record BidsDto(
        @Schema(description = "Bids in the current page")
        List<BidDetailDto> bids,
        @Schema(description = "Total number of bids across all pages", example = "42")
        Long totalBids,
        @Schema(description = "Total number of pages available", example = "5")
        Integer totalPages,
        @Schema(description = "Zero-based index of the current page", example = "0")
        Integer currentPage,
        @Schema(description = "Whether this is the final page", example = "false")
        Boolean isLastPage,
        @Schema(description = "Whether this is the first page", example = "true")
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
