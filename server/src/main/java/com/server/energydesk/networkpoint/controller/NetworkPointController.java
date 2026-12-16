package com.server.energydesk.networkpoint.controller;

import com.server.energydesk.common.exception.dto.ErrorDto;
import com.server.energydesk.networkpoint.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.networkpoint.dto.NetworkPointDto;
import com.server.energydesk.networkpoint.dto.NetworkPointsDto;
import com.server.energydesk.networkpoint.dto.OperatorNetworkPointsDto;
import com.server.energydesk.networkpoint.service.NetworkPointService;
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

import java.util.UUID;

@RestController
@Tag(
    name = "Network Point",
    description = "Operations for network points operated at gas entry and exit locations"
)
public class NetworkPointController {
    private final NetworkPointService networkPointService;

    public NetworkPointController(NetworkPointService networkPointService) {
        this.networkPointService = networkPointService;
    }

    @PostMapping(path ="/api/{version}/operators/{operatorId}/network-points", version = "v1")
    @Operation(
        summary = "Create a network point for an operator",
        description = "Creates an ENTRY or EXIT gas network point owned by the identified operator. "
                + "The point stores the routing location name, country, gas type, and flow unit used in capacity workflows."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Network point successfully created",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = NetworkPointDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid network point data or validation failure",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The identified operator does not exist",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "A database data-integrity constraint prevents the network point from being created",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        )
    })
    public ResponseEntity<NetworkPointDto> createNetworkPoint(
            @Parameter(description = "Unique identifier of the operator that owns the network point", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("operatorId") UUID operatorId,
            @Valid @RequestBody NetworkPointCreateRequestDto networkPointCreateRequestDto
    ) {
        var networkPointDto = this.networkPointService.createNetworkPoint(operatorId, networkPointCreateRequestDto);
        return new ResponseEntity<>(networkPointDto, HttpStatus.CREATED);
    }

    @GetMapping(path ="/api/{version}/operators/{operatorId}/network-points", version = "v1")
    @Operation(
        summary = "Get network points for an operator",
        description = "Returns a paginated list of network points owned by the identified operator, together with the operator details. "
                + "Pagination is normalized by the server: missing or negative page values use page 0; missing or non-positive size "
                + "values use 10; and size values above 100 are capped at 100."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Operator and its network points successfully retrieved",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = OperatorNetworkPointsDto.class)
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
            responseCode = "404",
            description = "The identified operator does not exist",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        )
    })
    public ResponseEntity<OperatorNetworkPointsDto> getOperatorNetworkPoints(
            @Parameter(description = "Unique identifier of the operator whose network points are requested", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable("operatorId") UUID operatorId,
            @Parameter(description = "Number of network points per page. Missing or non-positive values use 10; values above 100 are capped at 100.", example = "10")
            @RequestParam(value = "size", required = false) Integer size,
            @Parameter(description = "Zero-based page index. Missing or negative values are normalized to 0.", example = "0")
            @RequestParam(value = "page", required = false) Integer page
    ) {
        var operatorNetworkPoints = this.networkPointService.getOperatorNetworkPoints(operatorId, page, size);
        return new ResponseEntity<>(operatorNetworkPoints, HttpStatus.OK);
    }

    @GetMapping(path = "/api/{version}/network-points", version = "v1")
    @Operation(
        summary = "Get all network points",
        description = "Returns a paginated list of gas network points across all operators. "
                + "Each point includes its owning operator. Pagination is normalized by the server: missing or negative page "
                + "values use page 0; missing or non-positive size values use 10; and size values above 100 are capped at 100."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Network points successfully retrieved",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = NetworkPointsDto.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid pagination request",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ErrorDto.class)
            )
        )
    })
    public ResponseEntity<NetworkPointsDto> getNetworkPoints(
            @Parameter(description = "Number of network points per page. Missing or non-positive values use 10; values above 100 are capped at 100.", example = "10")
            @RequestParam(value = "size", required = false) Integer size,
            @Parameter(description = "Zero-based page index. Missing or negative values are normalized to 0.", example = "0")
            @RequestParam(value = "page", required = false) Integer page
    ) {
        var result = this.networkPointService.getNetworkPoints(page, size);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
