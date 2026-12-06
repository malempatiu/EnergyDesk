package com.server.energydesk.bid.repo;

import com.server.energydesk.bid.entity.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BidRepository extends JpaRepository<Bid, UUID> {
    Optional<Bid> findByAuctionIdAndShipperId(UUID auctionId, UUID shipperId);
}
