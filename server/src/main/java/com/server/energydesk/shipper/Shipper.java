package com.server.energydesk.shipper;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="shippers")
@AllArgsConstructor
@NoArgsConstructor
public class Shipper {
    @Id
    @Column(name="id")
    private UUID id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name="e-mail", nullable = false, unique = true)
    private String email;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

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
