package com.server.energydesk.operator;

import com.server.energydesk.network.NetworkPoint;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="operators")
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Operator {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name="company_name", nullable = false)
    private String companyName;

    @Column(name="e-mail", nullable = false, unique = true)
    private String email;

    @Column(name="country", nullable = false)
    private String country;

    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "operator", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NetworkPoint> networkPoints;

    @PrePersist
    void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }

        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public void add(NetworkPoint networkPoint) {
        if (this.networkPoints == null) {
            this.networkPoints = new ArrayList<>();
        }

        this.networkPoints.add(networkPoint);
        networkPoint.assignOperator(this);
    }
}
