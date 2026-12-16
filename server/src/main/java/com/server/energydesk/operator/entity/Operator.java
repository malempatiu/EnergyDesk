package com.server.energydesk.operator.entity;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="operators")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Operator {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name="company_name", nullable = false)
    private String companyName;

    @Column(name="email", nullable = false, unique = true)
    private String email;

    @Column(name="address", nullable = false)
    private String address;

    @Column(name="phone", nullable = false)
    private String phone;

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
        networkPoint.setOperator(this);
    }
}
