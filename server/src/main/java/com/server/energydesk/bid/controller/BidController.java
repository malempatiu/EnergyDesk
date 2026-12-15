package com.server.energydesk.bid.controller;

import com.server.energydesk.bid.dto.*;
import com.server.energydesk.bid.service.BidService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/{version}/bids")
public class BidController {
    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping(version = "v1")
    public ResponseEntity<BidSummaryDto> createBid(@Valid @RequestBody BidCreateRequestDto bidCreateRequestDto) {
        var result = this.bidService.createBid(bidCreateRequestDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @GetMapping(path = "/{bidId}", version = "v1")
    public ResponseEntity<BidDetailDto> getBid(@PathVariable UUID bidId) {
        var result = this.bidService.getBid(bidId);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PatchMapping(path = "/{bidId}", version = "v1")
    public ResponseEntity<BidSummaryDto> updateBid(
            @PathVariable UUID bidId,
            @RequestParam UUID shipperId, // TODO: authentication should determine the shipper identity instead.
            @Valid @RequestBody BidUpdateRequestDto dto
    ) {
        var result = this.bidService.updateBid(bidId, shipperId, dto);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(version = "v1")
    public ResponseEntity<BidsDto> getBids(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size
    ) {
        var result = this.bidService.getBids(page, size);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
