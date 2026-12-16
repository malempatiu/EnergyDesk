package com.server.energydesk.common.exception.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "API error returned for validation, missing resources, or conflicting requests")
public record ErrorDto(
        @Schema(description = "Human-readable explanation of why the request failed",
                example = "Auction not found for the given id: 3fa85f64-5717-4562-b3fc-2c963f66afa6")
        String message,
        @Schema(description = "HTTP status code for the error", example = "404")
        int status
) {
}
