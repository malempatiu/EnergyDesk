package com.server.energydesk.shipper.service;
import com.server.energydesk.shipper.dto.ShipperCreateRequestDto;
import com.server.energydesk.shipper.dto.ShipperDto;
import com.server.energydesk.shipper.dto.ShippersDto;

public interface ShipperService {
    ShipperDto createShipper(ShipperCreateRequestDto shipperCreateRequestDto);
    ShippersDto getShippers(Integer page, Integer size);
}
