package com.server.energydesk.bid.entity;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.shipper.entity.Shipper;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "bids",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_bid_auction_shipper",
                        columnNames = {"auction_id", "shipper_id"}
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipper_id", nullable = false)
    private Shipper shipper;

    @Column(name = "required_capacity", nullable = false, precision = 15, scale = 3)
    private BigDecimal requiredCapacity;

    @Column(name = "bid_price", nullable = false, precision = 15, scale = 4)
    private BigDecimal bidPrice;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "created_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        submittedAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
