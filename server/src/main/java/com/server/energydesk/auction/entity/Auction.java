package com.server.energydesk.auction.entity;

import com.server.energydesk.network.entity.NetworkPoint;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="auctions")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Auction {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "available_capacity", nullable = false)
    private Double availableCapacity;

    @Column(name = "minimum_bid_price", nullable = false)
    private Double minimumBidPrice;

    @Column(name = "opening_time", nullable = false)
    private Instant openingTime;

    @Column(name = "closing_time", nullable = false)
    private Instant closingTime;

    @Column(name = "capacity_start_time", nullable = false)
    private Instant capacityStartTime;

    @Column(name = "capacity_end_time", nullable = false)
    private Instant capacityEndTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name="auction_status", nullable = false)
    private AuctionStatus auctionStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="network_point_id", nullable=false)
    private NetworkPoint networkPoint;

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
