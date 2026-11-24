package com.server.energydesk.network.controller;

import com.server.energydesk.network.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.network.dto.NetworkPointDto;
import com.server.energydesk.network.dto.NetworkPointsDto;
import com.server.energydesk.network.dto.OperatorNetworkPointsDto;
import com.server.energydesk.network.service.NetworkPointService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class NetworkPointController {
    private final NetworkPointService networkPointService;

    public NetworkPointController(NetworkPointService networkPointService) {
        this.networkPointService = networkPointService;
    }

    @PostMapping(path ="/api/{version}/operators/{operatorId}/network-points", version = "v1")
    public ResponseEntity<NetworkPointDto> createNetworkPoint(
            @PathVariable("operatorId") UUID operatorId,
            @Valid @RequestBody NetworkPointCreateRequestDto networkPointCreateRequestDto
    ) {
        var networkPointDto = this.networkPointService.createNetworkPoint(operatorId, networkPointCreateRequestDto);
        return new ResponseEntity<>(networkPointDto, HttpStatus.CREATED);
    }

    @GetMapping(path ="/api/{version}/operators/{operatorId}/network-points", version = "v1")
    public ResponseEntity<OperatorNetworkPointsDto> getOperatorNetworkPoints(
            @PathVariable("operatorId") UUID operatorId,
            @RequestParam("size") Integer size,
            @RequestParam("page") Integer page
    ) {
        var operatorNetworkPoints = this.networkPointService.getOperatorNetworkPoints(
                operatorId,
                size == null || size < 0 ? 2 : size,
                page == null || page < 0 ? 0 : page
        );
        return new ResponseEntity<>(operatorNetworkPoints, HttpStatus.OK);
    }

    @GetMapping(path = "/api/{version}/network-points", version = "v1")
    public ResponseEntity<NetworkPointsDto> getNetworkPoints(
            @RequestParam("size") Integer size,
            @RequestParam("page") Integer page
    ) {
        var result = this.networkPointService.getNetworkPoints(
                size == null || size < 0 ? 2 : size,
                page == null || page < 0 ? 0 : page
        );
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
