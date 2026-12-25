package com.server.energydesk.auction.entity;

import com.server.energydesk.bid.entity.Bid;
import com.server.energydesk.networkpoint.entity.NetworkPoint;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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

    @Column(name = "available_capacity", nullable = false, precision = 15, scale = 3)
    private BigDecimal availableCapacity;

    @Column(name = "minimum_bid_price", nullable = false, precision = 15, scale = 4)
    private BigDecimal minimumBidPrice;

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

    @OneToMany(mappedBy = "auction", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bid> bids = new ArrayList<>();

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
