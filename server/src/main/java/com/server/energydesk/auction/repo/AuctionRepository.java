package com.server.energydesk.auction.repo;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.auction.entity.AuctionStatus;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.w3c.dom.stylesheets.LinkStyle;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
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

    @EntityGraph(attributePaths = {"networkPoint"})
    @Query("SELECT a FROM Auction a")
    @NonNull
    Page<Auction> findAll(@NonNull Pageable pageable);

    @EntityGraph(attributePaths = {"networkPoint"})
    @Query("SELECT a FROM Auction a WHERE a.auctionStatus = :auctionStatus")
    Page<Auction> findAllByAuctionStatus(
            @Param("auctionStatus") AuctionStatus auctionStatus,
            @NonNull Pageable pageable
    );

    @EntityGraph(attributePaths = {"networkPoint"})
    @Query("SELECT a FROM Auction a WHERE a.id = :auctionId")
    Optional<Auction> findByIdWithNetworkPoint(@Param("auctionId") UUID auctionId);

    @Query("SELECT a FROM Auction a where a.auctionStatus = :status AND a.openingTime <= :now ")
    List<Auction> findAuctionsReadyToOpen(
            @Param("status") AuctionStatus status,
            @Param("now") Instant now
    );

    @Query("SELECT a FROM Auction a where a.auctionStatus = :status AND a.closingTime <= :now ")
    List<Auction> findAuctionsReadyToClose(
            @Param("status") AuctionStatus status,
            @Param("now") Instant now
    );
}
