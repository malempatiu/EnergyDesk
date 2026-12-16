package com.server.energydesk.networkpoint.entity;

import com.server.energydesk.auction.entity.Auction;
import com.server.energydesk.operator.entity.Operator;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="network_points")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class NetworkPoint {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="country", nullable = false)
    private String country;

    @Column(name="flow_unit", nullable = false)
    private String flowUnit;

    @Column(name="type_of_gas", nullable = false)
    private String typeOfGas;

    @Enumerated(EnumType.STRING)
    @Column(name="point_type", nullable = false)
    private NetworkPointType pointType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="operator_id", nullable = false)
    private Operator operator;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "networkPoint", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Auction> auctions;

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
