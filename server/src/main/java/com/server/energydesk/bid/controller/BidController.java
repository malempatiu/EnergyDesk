package com.server.energydesk.bid.controller;

import com.server.energydesk.bid.dto.*;
import com.server.energydesk.bid.service.BidService;
import com.server.energydesk.common.exception.dto.ErrorDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/{version}/bids")
@Tag(name = "Bids", description = "Operations for submitting, viewing, and updating shipper bids in capacity auctions")
public class BidController {
    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping(version = "v1")
    @Operation(
            summary = "Submit a bid for an open auction",
            description = "Creates one bid for a shipper and auction. The auction must be OPEN, the shipper and auction must exist, the shipper must not already have bid for the auction, the requested capacity must not exceed the auction's available capacity, and the price must meet the auction minimum."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bid submitted successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BidSummaryDto.class))),
            @ApiResponse(responseCode = "400", description = "The capacity or price fails validation or exceeds the auction limits",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "404", description = "The auction or shipper does not exist",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "The auction is not open, the shipper already has a bid for the auction, or a database conflict occurs",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class)))
    })
    public ResponseEntity<BidSummaryDto> createBid(@Valid @RequestBody BidCreateRequestDto bidCreateRequestDto) {
        var result = this.bidService.createBid(bidCreateRequestDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping(path = "/{bidId}", version = "v1")
    @Operation(
            summary = "Get bid details",
            description = "Returns the bid, its auction summary, and its owning shipper. This is a read-only lookup; updating the bid requires a separate PATCH request."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bid details retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BidDetailDto.class))),
            @ApiResponse(responseCode = "404", description = "No bid exists with the supplied bid identifier",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class)))
    })
    public ResponseEntity<BidDetailDto> getBid(
            @Parameter(description = "Unique identifier of the bid", required = true, example = "7b4e6f3a-9c21-4d58-b8e1-2f6a8c0d4312")
            @PathVariable UUID bidId) {
        var result = this.bidService.getBid(bidId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PatchMapping(path = "/{bidId}", version = "v1")
    @Operation(
            summary = "Update a shipper bid",
            description = "Updates the requested capacity and bid price for an existing bid. The supplied shipper must own the bid, and the associated auction must be OPEN. The submitted timestamp remains unchanged and the update timestamp is refreshed."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bid updated successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BidSummaryDto.class))),
            @ApiResponse(responseCode = "400", description = "The updated capacity or price fails validation or exceeds the auction limits",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "404", description = "No bid exists with the supplied bid identifier",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "The bid belongs to another shipper, the auction is not open, or an optimistic locking conflict occurs",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorDto.class)))
    })
    public ResponseEntity<BidSummaryDto> updateBid(
            @Parameter(description = "Unique identifier of the bid to update", required = true, example = "7b4e6f3a-9c21-4d58-b8e1-2f6a8c0d4312")
            @PathVariable UUID bidId,
            @Parameter(description = "Identifier of the shipper that owns the bid; authentication does not yet derive this identity", required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000")
            @RequestParam UUID shipperId,
            @Valid @RequestBody BidUpdateRequestDto dto
    ) {
        var result = this.bidService.updateBid(bidId, shipperId, dto);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(version = "v1")
    @Operation(
            summary = "List bids",
            description = "Returns a page of all bids, including each bid's auction and shipper. Results use the JPA repository's default ordering because no sort parameter is implemented."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paginated bids retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BidsDto.class)))
    })
    public ResponseEntity<BidsDto> getBids(
            @Parameter(description = "Zero-based page index. Missing or negative values use the default page 0.", example = "0")
            @RequestParam(value = "page", required = false) Integer page,
            @Parameter(description = "Page size. Missing or zero/negative values use 10; values above 100 are capped at 100.", example = "10")
            @RequestParam(value = "size", required = false) Integer size
    ) {
        var result = this.bidService.getBids(page, size);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
