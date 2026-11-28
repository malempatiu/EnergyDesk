package com.server.energydesk.auction.service.impl;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import com.server.energydesk.auction.dto.AuctionSummaryDto;
import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import com.server.energydesk.auction.repo.AuctionRepository;
import com.server.energydesk.auction.service.AuctionService;
import com.server.energydesk.network.repo.NetworkPointRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuctionServiceImpl implements AuctionService {
    private final AuctionRepository auctionRepo;
    private final NetworkPointRepository networkPointRepo;

    public AuctionServiceImpl(AuctionRepository auctionRepo, NetworkPointRepository networkPointRepo) {
        this.auctionRepo = auctionRepo;
        this.networkPointRepo = networkPointRepo;
    }


    @Override
    @Transactional
    public AuctionSummaryDto createAuction(AuctionCreateRequestDto dto) {
        var networkPoint = this.networkPointRepo.findById(
                dto.networkPointId()
        ).orElseThrow(() -> new EntityNotFoundException("No NetworkPoint found for the given id: "+dto.networkPointId()));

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

        return AuctionSummaryDto.from(auction);
    }

    private void validateNoOverlappingAuction(AuctionCreateRequestDto dto) {
        boolean isOverlapping = this.auctionRepo.existsOverlappingAuction(
                dto.networkPointId(),
                dto.capacityStartTime(),
                dto.capacityEndTime(),
                AuctionStatus.DRAFT
        );
        if (isOverlapping) {
            throw new IllegalStateException("An auction already exists for this network point and capacity period.");
        }
    }
}
