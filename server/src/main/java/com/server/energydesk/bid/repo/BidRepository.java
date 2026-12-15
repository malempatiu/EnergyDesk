package com.server.energydesk.bid.repo;

import com.server.energydesk.bid.entity.Bid;
import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {
    Optional<Bid> findByAuctionIdAndShipperId(UUID auctionId, UUID shipperId);

    @EntityGraph(attributePaths = {"auction", "shipper"})
    @Query("SELECT b FROM Bid b")
    @Nonnull
    Page<Bid> findAll(@Nonnull Pageable pageable);
}
