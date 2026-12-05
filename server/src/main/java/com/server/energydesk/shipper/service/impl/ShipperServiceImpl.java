package com.server.energydesk.shipper.service.impl;

import com.server.energydesk.common.PaginationHelper;
import com.server.energydesk.shipper.dto.ShipperCreateRequestDto;
import com.server.energydesk.shipper.dto.ShipperDto;
import com.server.energydesk.shipper.dto.ShippersDto;
import com.server.energydesk.shipper.entity.Shipper;
import com.server.energydesk.shipper.repo.ShipperRepository;
import com.server.energydesk.shipper.service.ShipperService;
import jakarta.persistence.EntityExistsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShipperServiceImpl implements ShipperService {
    private final ShipperRepository shipperRepo;

    public ShipperServiceImpl(ShipperRepository shipperRepository) {
        this.shipperRepo = shipperRepository;
    }

    @Override
    @Transactional
    public ShipperDto createShipper(ShipperCreateRequestDto shipperCreateRequestDto) {
        if (this.shipperRepo.findByEmail(shipperCreateRequestDto.email()).isPresent()) {
            throw new EntityExistsException("Shipper with email " + shipperCreateRequestDto.email() + " already exists");
        }
        var shipper = Shipper
                .builder()
                .companyName(shipperCreateRequestDto.companyName())
                .address(shipperCreateRequestDto.address())
                .phone(shipperCreateRequestDto.phone())
                .email(shipperCreateRequestDto.email())
                .build();
        var result = this.shipperRepo.save(shipper);
        return ShipperDto.from(result);
    }

    @Override
    public ShippersDto getShippers(Integer page, Integer size) {
        var result = this.shipperRepo.findAll(PaginationHelper.of(page, size));
        return ShippersDto.from(result);
    }
}
