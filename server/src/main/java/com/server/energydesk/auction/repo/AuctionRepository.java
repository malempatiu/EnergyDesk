package com.server.energydesk.auction.repo;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface AuctionRepository extends JpaRepository<Auction, UUID> {
    @Query("""
        SELECT COUNT(a) > 0
        FROM Auction a
        WHERE a.networkPoint.id = :networkPointId
          AND a.auctionStatus <> :excludingStatus
          AND a.capacityStartTime < :newCapacityEndTime
          AND a.capacityEndTime > :newCapacityStartTime
    """)
    boolean existsOverlappingAuction(
            @Param("networkPointId") UUID networkPointId,
            @Param("newCapacityStartTime") Instant newCapacityStartTime,
            @Param("newCapacityEndTime") Instant newCapacityEndTime,
            @Param("excludingStatus") AuctionStatus excludingStatus
    );
}
