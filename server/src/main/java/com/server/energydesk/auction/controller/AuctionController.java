package com.server.energydesk.auction.controller;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionDetailDto;
import com.server.energydesk.auction.dto.AuctionPublishDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.dto.AuctionsDto;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path="/api/{version}/auctions")
public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping(version = "v1")
    public ResponseEntity<AuctionSummaryDto> createAuction(@Valid @RequestBody AuctionCreateRequestDto auctionCreateRequestDto) {
        var result = this.auctionService.createAuction(auctionCreateRequestDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    public ResponseEntity<AuctionsDto> getAuctions(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "status", required = false) AuctionStatus status
    ) {
        var result = this.auctionService.getAuctions(
                page == null || page < 0 ? 0 : page,
                size == null || size < 0 ? 5 : size,
                status
        );
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(path = "/{auctionId}", version = "v1")
    public ResponseEntity<AuctionDetailDto> getAuction(
            @PathVariable UUID auctionId
    ) {
        var result = this.auctionService.getAuction(auctionId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PatchMapping(path = "/{auctionId}/publish", version = "v1")
    public ResponseEntity<AuctionPublishDto> publishAuction(@PathVariable UUID auctionId) {
        var result = this.auctionService.publishAuction(auctionId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
