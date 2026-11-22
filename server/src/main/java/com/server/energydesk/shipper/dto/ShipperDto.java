package com.server.energydesk.shipper.dto;

import java.time.Instant;
import java.util.UUID;

public record ShipperDto(
        UUID id,
        String companyName,
        String email,
        String address,
        String phone,
        Instant createdAt
) { }
