package com.server.energydesk.auction.validation;

import com.server.energydesk.auction.dto.AuctionCreateRequestDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Instant;

public class AuctionPeriodValidator
        implements ConstraintValidator<ValidAuctionPeriod, AuctionCreateRequestDto> {

    @Override
    public boolean isValid(
            AuctionCreateRequestDto dto,
            ConstraintValidatorContext context
    ) {
        if (dto == null) {
            return true;
        }

        // Let @NotNull handle missing timestamp fields.
        if (dto.openingTime() == null
                || dto.closingTime() == null
                || dto.capacityStartTime() == null
                || dto.capacityEndTime() == null) {
            return true;
        }

        // Use the Bean Validation clock so time-dependent tests can be controlled.
        Instant now = Instant.now(context.getClockProvider().getClock());

        boolean valid = true;

        context.disableDefaultConstraintViolation();

        // Opening time must be now or in the future.
        if (dto.openingTime().isBefore(now)) {
            addViolation(
                    context,
                    "openingTime",
                    "Opening time must be now or in the future"
            );
            valid = false;
        }

        // Closing time must be after opening time.
        if (!dto.closingTime().isAfter(dto.openingTime())) {
            addViolation(
                    context,
                    "closingTime",
                    "Closing time must be after opening time"
            );
            valid = false;
        }

        // Capacity start time must be after auction closing time.
        if (!dto.capacityStartTime().isAfter(dto.closingTime())) {
            addViolation(
                    context,
                    "capacityStartTime",
                    "Capacity start time must be after auction closing time"
            );
            valid = false;
        }

        // Capacity end time must be after capacity start time.
        if (!dto.capacityEndTime().isAfter(dto.capacityStartTime())) {
            addViolation(
                    context,
                    "capacityEndTime",
                    "Capacity end time must be after capacity start time"
            );
            valid = false;
        }

        return valid;
    }

    private void addViolation(
            ConstraintValidatorContext context,
            String field,
            String message
    ) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}