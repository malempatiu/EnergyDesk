package com.server.energydesk.network.controller;

import com.server.energydesk.network.dto.NetworkPointCreateRequestDto;
import com.server.energydesk.network.dto.NetworkPointDto;
import com.server.energydesk.network.service.NetworkPointService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path="/api/{version}/operators/{operatorId}/network-points")
public class NetworkPointController {
    private final NetworkPointService networkPointService;

    public NetworkPointController(NetworkPointService networkPointService) {
        this.networkPointService = networkPointService;
    }

    @PostMapping(version = "v1")
    public ResponseEntity<NetworkPointDto> createNetworkPoint(
            @PathVariable("operatorId") UUID operatorId,
            @Valid @RequestBody NetworkPointCreateRequestDto networkPointCreateRequestDto
    ) {
        var networkPointDto = this.networkPointService.createNetworkPoint(operatorId, networkPointCreateRequestDto);
        return new ResponseEntity<>(networkPointDto, HttpStatus.CREATED);
    }
}
