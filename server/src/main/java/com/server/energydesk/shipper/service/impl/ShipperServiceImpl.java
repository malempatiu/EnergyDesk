package com.server.energydesk.shipper.service.impl;

import com.server.energydesk.shipper.dto.ShipperCreateRequestDto;
import com.server.energydesk.shipper.dto.ShipperDto;
import com.server.energydesk.shipper.dto.ShippersDto;
import com.server.energydesk.shipper.entity.Shipper;
import com.server.energydesk.shipper.repo.ShipperRepository;
import com.server.energydesk.shipper.service.ShipperService;
import jakarta.persistence.EntityExistsException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ShipperServiceImpl implements ShipperService {
    private final ShipperRepository shipperRepo;

    public ShipperServiceImpl(ShipperRepository shipperRepository) {
        this.shipperRepo = shipperRepository;
    }

    @Override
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
        return new ShipperDto(
                result.getId(),
                result.getCompanyName(),
                result.getEmail(),
                result.getAddress(),
                result.getPhone(),
                result.getCreatedAt()
        );
    }

    @Override
    public ShippersDto getShippers(Integer page, Integer size) {
        var result = this.shipperRepo.findAll(PageRequest.of(page, size));

        var shippers = result.stream().map(shipper -> {
            return new ShipperDto(
                    shipper.getId(),
                    shipper.getCompanyName(),
                    shipper.getEmail(),
                    shipper.getAddress(),
                    shipper.getPhone(),
                    shipper.getCreatedAt()
            );
        }).toList();

        return new ShippersDto(
                shippers,
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.isLast(),
                result.isFirst()
        );
    }
}
