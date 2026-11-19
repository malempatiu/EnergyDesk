package com.server.energydesk.operator.dto;

import java.time.Instant;
import java.util.UUID;

public record OperatorDto(UUID id, String companyName, String email, String country, Instant createdAt) { }
