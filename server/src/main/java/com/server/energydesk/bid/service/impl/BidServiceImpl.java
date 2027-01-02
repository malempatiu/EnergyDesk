package com.server.energydesk.bid.service.impl;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.bid.dto.*;
import com.server.energydesk.bid.entity.Bid;
import com.server.energydesk.bid.repo.BidRepository;
import com.server.energydesk.bid.service.BidService;
import com.server.energydesk.common.exception.BadRequestException;
import com.server.energydesk.common.exception.ResourceConflictException;
import com.server.energydesk.common.exception.ResourceNotFoundException;
import com.server.energydesk.common.helpers.PaginationHelper;
import com.server.energydesk.shipper.entity.Shipper;
import com.server.energydesk.shipper.repo.ShipperRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class BidServiceImpl implements BidService {
    private final BidRepository bidRepo;
    private final AuctionRepository auctionRepo;
    private final ShipperRepository shipperRepo;

    @Override
    @Transactional
    public BidSummaryDto createBid(BidCreateRequestDto dto) {
        var auction = this.auctionRepo.findById(
                dto.auctionId()
        ).orElseThrow(() -> new ResourceNotFoundException("Auction not found!"));

        if (auction.getAuctionStatus() != AuctionStatus.OPEN) {
            throw new ResourceConflictException("Bids can only be submitted for open auctions");
        }

        Shipper shipper = this.shipperRepo.findById(
                dto.shipperId()
        ).orElseThrow(() -> new ResourceNotFoundException("Shipper not found"));

        if (this.bidRepo.findByAuctionIdAndShipperId(dto.auctionId(), dto.shipperId()).isPresent()) {
            throw new ResourceConflictException("Shipper has already submitted a bid for this auction");
        }

        this.validateBidRequest(dto, auction);

        Bid bid = Bid.builder()
                .auction(auction)
                .shipper(shipper)
                .requiredCapacity(dto.requestedCapacity())
                .bidPrice(dto.bidPrice())
                .build();

        var result = this.bidRepo.save(bid);
        log.info(
                "Bid created: bidId={}, auctionId={}, shipperId={}",
                result.getId(),
                auction.getId(),
                shipper.getId()
        );
        return BidSummaryDto.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public BidDetailDto getBid(UUID id) {
        var bid = this.bidRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));
        return BidDetailDto.from(bid);
    }

    @Override
    @Transactional
    public BidSummaryDto updateBid(UUID id, UUID shipperId, BidUpdateRequestDto dto) {
        Bid bid = this.bidRepo
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));

        if (!bid.getShipper().getId().equals(shipperId)) {
            throw new ResourceConflictException("Bid does not belong to this shipper");
        }

        Auction auction = bid.getAuction();

        if (auction.getAuctionStatus() != AuctionStatus.OPEN) {
            throw new ResourceConflictException("Bids can only be updated for open auctions");
        }

        this.validateBidRequest(
                new BidCreateRequestDto(
                        auction.getId(),
                        shipperId,
                        dto.requestedCapacity(),
                        dto.bidPrice()
                ),
                auction
        );

        bid.setRequiredCapacity(dto.requestedCapacity());
        bid.setBidPrice(dto.bidPrice());

        log.info(
                "Bid updated: bidId={}, auctionId={}, shipperId={}",
                bid.getId(),
                auction.getId(),
                shipperId
        );
        return BidSummaryDto.from(bid);
    }

    @Override
    @Transactional(readOnly = true)
    public BidsDto getBids(Integer page, Integer size) {
        var result = this.bidRepo.findAll(PaginationHelper.of(page, size));
        return BidsDto.from(result);
    }

    private void validateBidRequest(BidCreateRequestDto dto, Auction auction) {

        if (dto.requestedCapacity().signum() <= 0) {
            throw new BadRequestException("Requested capacity must be greater than zero");
        }

        if (dto.requestedCapacity().compareTo(auction.getAvailableCapacity()) > 0) {
            throw new BadRequestException(
                    "Requested capacity cannot exceed auction available capacity"
            );
        }

        if (dto.bidPrice().compareTo(auction.getMinimumBidPrice()) < 0) {
            throw new BadRequestException("Bid price must be at least the minimum bid price");
        }
    }
}
