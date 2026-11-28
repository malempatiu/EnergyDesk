package com.server.energydesk.auction.controller;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path="/api/{version}/auctions")
public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @PostMapping
    public ResponseEntity<AuctionSummaryDto> createAuction(@Valid @RequestBody AuctionCreateRequestDto auctionCreateRequestDto) {
        var result = this.auctionService.createAuction(auctionCreateRequestDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}
