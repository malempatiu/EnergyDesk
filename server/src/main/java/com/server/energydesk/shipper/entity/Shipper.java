package com.server.energydesk.shipper.entity;

import com.server.energydesk.bid.entity.Bid;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="shippers")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Shipper {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name="email", nullable = false, unique = true)
    private String email;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "shipper", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bid> bids = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }

        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }
}
