package com.server.energydesk.network;

import com.server.energydesk.operator.Operator;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="network_points")
@NoArgsConstructor
@AllArgsConstructor
public class NetworkPoint {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="country", nullable = false)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name="type", nullable = false)
    private NetworkPointType type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="operator_id", nullable = false)
    private Operator operator;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void assignOperator(Operator operator) {
        this.operator = operator;
    }
}
