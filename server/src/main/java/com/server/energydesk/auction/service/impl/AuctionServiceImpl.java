package com.server.energydesk.auction.service.impl;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionDetailDto;
import com.server.energydesk.auction.dto.AuctionPublishDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.dto.AuctionsDto;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.auction.service.AuctionService;
import com.server.energydesk.common.exception.ResourceConflictException;
import com.server.energydesk.common.exception.ResourceNotFoundException;
import com.server.energydesk.common.helpers.PaginationHelper;
import com.server.energydesk.networkpoint.repo.NetworkPointRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuctionServiceImpl implements AuctionService {
    private static final Logger log = LoggerFactory.getLogger(AuctionServiceImpl.class);

    private final AuctionRepository auctionRepo;
    private final NetworkPointRepository networkPointRepo;

    public AuctionServiceImpl(AuctionRepository auctionRepo, NetworkPointRepository networkPointRepo) {
        this.auctionRepo = auctionRepo;
        this.networkPointRepo = networkPointRepo;
    }


    @Override
    @Transactional
    public AuctionSummaryDto createAuction(AuctionCreateRequestDto dto) {
        var networkPoint = this.networkPointRepo
                .findById(dto.networkPointId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No NetworkPoint found for the given id: "+dto.networkPointId()
                ));

        this.validateNoOverlappingAuction(dto);

        var auction = this.auctionRepo.save(
                Auction
                        .builder()
                        .networkPoint(networkPoint)
                        .auctionStatus(AuctionStatus.DRAFT)
                        .openingTime(dto.openingTime())
                        .closingTime(dto.closingTime())
                        .availableCapacity(dto.availableCapacity())
                        .minimumBidPrice(dto.minimumBidPrice())
                        .capacityStartTime(dto.capacityStartTime())
                        .capacityEndTime(dto.capacityEndTime())
                        .title(dto.title())
                        .build()
        );

        log.info("Auction created: auctionId={}, networkPointId={}", auction.getId(), networkPoint.getId());
        return AuctionSummaryDto.from(auction);
    }

    @Override
    @Transactional
    public AuctionPublishDto publishAuction(UUID auctionId) {
        var auction = this.auctionRepo.findById(auctionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Auction not found for the given id: " + auctionId
                ));

        if (auction.getAuctionStatus() != AuctionStatus.DRAFT) {
            throw new ResourceConflictException("Only draft auctions can be published.");
        }

        var now = Instant.now();
        if (!auction.getClosingTime().isAfter(auction.getOpeningTime())) {
            throw new ResourceConflictException("Closing time must be after opening time.");
        }
        if (!auction.getClosingTime().isAfter(now)) {
            throw new ResourceConflictException("Closing time must be in the future.");
        }
        if (!auction.getCapacityStartTime().isBefore(auction.getCapacityEndTime())) {
            throw new ResourceConflictException("Capacity start time must be before capacity end time.");
        }
        if (auction.getAvailableCapacity().signum() <= 0) {
            throw new ResourceConflictException("Available capacity must be greater than zero.");
        }
        if (auction.getMinimumBidPrice().signum() <= 0) {
            throw new ResourceConflictException("Minimum bid price must be greater than zero.");
        }
        this.validateNoOverlappingAuction(
                auction.getNetworkPoint().getId(),
                auction.getCapacityStartTime(),
                auction.getCapacityEndTime()
        );

        auction.setAuctionStatus(
                auction.getOpeningTime().isAfter(now) ? AuctionStatus.SCHEDULED : AuctionStatus.OPEN
        );
        auction.setUpdatedAt(now);
        log.info(
                "Auction published: auctionId={}, operatorId={}",
                auction.getId(),
                auction.getNetworkPoint().getOperator().getId()
        );
        return AuctionPublishDto.from(auction);
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionsDto getAuctions(Integer page, Integer size, AuctionStatus auctionStatus) {
        var pageable = PaginationHelper.of(page, size);
        var result = auctionStatus == null
                ? this.auctionRepo.findAll(pageable)
                : this.auctionRepo.findAllByAuctionStatus(auctionStatus, pageable);
        return AuctionsDto.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionDetailDto getAuction(UUID auctionId) {
        var auction = this.auctionRepo.findByIdWithNetworkPoint(auctionId)
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found for the given id: " + auctionId));
        return AuctionDetailDto.from(auction);
    }

    @Override
    @Transactional
    public void updateAuctionStatuses() {

        var now = Instant.now();

        // Find scheduled auctions whose opening time has arrived and update status to OPEN
        this.auctionRepo.findAuctionsReadyToOpen(
                AuctionStatus.SCHEDULED,
                now
        ).forEach(auction -> {
            auction.setAuctionStatus(AuctionStatus.OPEN);
            auction.setUpdatedAt(now);
        });

        // Find open auctions whose closing time has arrived and update status to CLOSE
        this.auctionRepo.findAuctionsReadyToClose(
                AuctionStatus.OPEN,
                now
        ).forEach(auction -> {
            auction.setAuctionStatus(AuctionStatus.CLOSED);
            auction.setUpdatedAt(now);
        });
    }

    private void validateNoOverlappingAuction(AuctionCreateRequestDto dto) {
        this.validateNoOverlappingAuction(dto.networkPointId(), dto.capacityStartTime(), dto.capacityEndTime());
    }

    private void validateNoOverlappingAuction(
            UUID networkPointId,
            Instant capacityStartTime,
            Instant capacityEndTime
    ) {
        boolean isOverlapping = this.auctionRepo.existsOverlappingAuction(
                networkPointId,
                capacityStartTime,
                capacityEndTime,
                AuctionStatus.DRAFT
        );
        if (isOverlapping) {
            throw new ResourceConflictException("An auction already exists for this network point and capacity period.");
        }
    }
}
