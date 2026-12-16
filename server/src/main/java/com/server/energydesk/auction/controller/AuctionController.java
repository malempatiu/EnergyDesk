package com.server.energydesk.auction.controller;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionDetailDto;
import com.server.energydesk.auction.dto.AuctionPublishDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.dto.AuctionsDto;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.service.AuctionService;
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
@RequestMapping(path="/api/{version}/auctions")
@Tag(
        name = "Auctions",
        description = "Operations for creating, publishing, listing, and retrieving capacity auctions"
)
public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping(version = "v1")
    @Operation(
            summary = "Create an auction draft",
            description = "Creates a DRAFT auction for the requested network point and capacity period. "
                    + "The bidding window must be in the future, capacity booking must start after bidding closes, "
                    + "and the capacity period must not overlap another auction for the same network point."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Auction draft created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuctionSummaryDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid auction data or auction period",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "The referenced network point does not exist",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A conflicting auction uses the same network point and an overlapping capacity period",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
    public ResponseEntity<AuctionSummaryDto> createAuction(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Auction draft settings, including bidding window and capacity booking period",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuctionCreateRequestDto.class))
            )
            @Valid @RequestBody AuctionCreateRequestDto auctionCreateRequestDto
    ) {
        var result = this.auctionService.createAuction(auctionCreateRequestDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    @Operation(
            summary = "List auctions",
            description = "Returns a paginated auction list, optionally filtered by lifecycle status. "
                    + "The repository has no custom sorting; pagination uses Spring Data's default unsorted order."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Auctions retrieved",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuctionsDto.class))
            )
    })
    public ResponseEntity<AuctionsDto> getAuctions(
            @Parameter(
                    description = "Zero-based page index. Missing or negative values normalize to 0.",
                    example = "0"
            )
            @RequestParam(value = "page", required = false) Integer page,
            @Parameter(
                    description = "Page size. Missing or zero/negative values use 10; values above 100 are limited to 100.",
                    example = "10"
            )
            @RequestParam(value = "size", required = false) Integer size,
            @Parameter(
                    description = "Optional auction lifecycle status filter",
                    example = "OPEN"
            )
            @RequestParam(value = "status", required = false) AuctionStatus status
    ) {
        var result = this.auctionService.getAuctions(page, size, status);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(path = "/{auctionId}", version = "v1")
    @Operation(
            summary = "Get auction details",
            description = "Retrieves an auction and its associated network point at every lifecycle stage."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Auction details retrieved",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuctionDetailDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No auction exists for the supplied ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
    public ResponseEntity<AuctionDetailDto> getAuction(
            @Parameter(
                    description = "Unique identifier of the auction",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
            @PathVariable UUID auctionId
    ) {
        var result = this.auctionService.getAuction(auctionId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PatchMapping(path = "/{auctionId}/publish", version = "v1")
    @Operation(
            summary = "Publish an auction",
            description = "Moves a DRAFT auction to SCHEDULED when its opening time is in the future, "
                    + "or OPEN when it can accept bids immediately. Publishing verifies the auction period, "
                    + "capacity values, and absence of overlapping auctions."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Auction published",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuctionPublishDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No auction exists for the supplied ID",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "The auction is not DRAFT or its period, capacity, price, or overlapping booking conflicts with publication",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class))
            )
    })
    public ResponseEntity<AuctionPublishDto> publishAuction(
            @Parameter(
                    description = "Unique identifier of the DRAFT auction to publish",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
            @PathVariable UUID auctionId
    ) {
        var result = this.auctionService.publishAuction(auctionId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
