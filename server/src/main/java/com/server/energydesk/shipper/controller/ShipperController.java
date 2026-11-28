package com.server.energydesk.shipper.controller;

import com.server.energydesk.shipper.dto.ShipperCreateRequestDto;
import com.server.energydesk.shipper.dto.ShipperDto;
import com.server.energydesk.shipper.dto.ShippersDto;
import com.server.energydesk.shipper.service.ShipperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/{version}/shippers")
public class ShipperController {
    private final ShipperService shipperService;

    public ShipperController(ShipperService shipperService) {
        this.shipperService = shipperService;
    }

    @PostMapping(version = "v1")
    public ResponseEntity<ShipperDto> createShipper(@Valid @RequestBody ShipperCreateRequestDto dto) {
        var shipperDto = this.shipperService.createShipper(dto);
        return new ResponseEntity<>(shipperDto, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    public ResponseEntity<ShippersDto> getShippers(@RequestParam("page") Integer page, @RequestParam("size")  Integer size) {
        var  shippersDto = this.shipperService.getShippers(
                page == null || page < 0 ? 0 : page,
                size == null || size < 0 ? 2 : size
        );
        return new ResponseEntity<>(shippersDto, HttpStatus.OK);
    }
}
