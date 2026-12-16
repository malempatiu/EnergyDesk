package com.server.energydesk.shipper.controller;

import com.server.energydesk.common.exception.dto.ErrorDto;
import com.server.energydesk.shipper.dto.ShipperCreateRequestDto;
import com.server.energydesk.shipper.dto.ShipperDto;
import com.server.energydesk.shipper.dto.ShippersDto;
import com.server.energydesk.shipper.service.ShipperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/{version}/shippers")
@Tag(
    name = "Shippers",
    description = "Operations for managing shippers that participate in capacity auctions"
)
public class ShipperController {
    private final ShipperService shipperService;

    public ShipperController(ShipperService shipperService) {
        this.shipperService = shipperService;
    }

    @PostMapping(version = "v1")
    @Operation(
        summary = "Register a new shipper",
        description = "Registers a company that can participate in the capacity auction workflow. "
                + "The email must be unique. Duplicate shipper registrations are rejected."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Shipper successfully registered",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ShipperDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or validation failure",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "A shipper with the supplied email address already exists",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        )
    })
    public ResponseEntity<ShipperDto> createShipper(@Valid @RequestBody ShipperCreateRequestDto dto) {
        var shipperDto = this.shipperService.createShipper(dto);
        return new ResponseEntity<>(shipperDto, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    @Operation(
        summary = "Get registered shippers",
        description = "Returns a paginated, unsorted list of registered shippers. "
                + "Pagination is normalized by the server: negative page values and missing page values use page 0, "
                + "while zero or negative size values use a size of 10 and values above 100 are capped at 100."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Shippers successfully retrieved",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ShippersDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or validation failure",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        )
    })
    public ResponseEntity<ShippersDto> getShippers(
        @Parameter(
            description = "A zero-based page index. Missing or negative values are normalized to 0.",
            example = "0"
        )
        @RequestParam(value = "page", required = false) Integer page,
        @Parameter(
            description = "Number of operators per page. Maximum 100.",
            example = "10"
        )
        @RequestParam(value = "size", required = false) Integer size
    ) {
        var  shippersDto = this.shipperService.getShippers(page, size);
        return new ResponseEntity<>(shippersDto, HttpStatus.OK);
    }
}
