package com.server.energydesk.network.dto;

import com.server.energydesk.network.entity.NetworkPointType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public record NetworkPointCreateRequestDto(
    @NotBlank(message = ERROR_MESSAGE_NAME_LENGTH)
    @Length(min = 5, max = 255, message = ERROR_MESSAGE_NAME_LENGTH)
    String name,
    @NotBlank(message = ERROR_MESSAGE_COUNTRY_LENGTH)
    @Length(min = 2, max = 60, message = ERROR_MESSAGE_COUNTRY_LENGTH)
    String country,
    @NotBlank(message = ERROR_MESSAGE_FLOW_UNIT_LENGTH)
    @Length(min = 2, max = 10, message = ERROR_MESSAGE_FLOW_UNIT_LENGTH)
    String flowUnit,
    @NotBlank(message = ERROR_MESSAGE_TYPE_OF_GAS_LENGTH)
    @Length(min = 2, max = 10, message = ERROR_MESSAGE_TYPE_OF_GAS_LENGTH)
    String typeOfGas,
    @NotNull(message = ERROR_MESSAGE_POINT_TYPE_LENGTH)
    NetworkPointType pointType
) {
    private static final String ERROR_MESSAGE_NAME_LENGTH = "Name must be between 5 and 255 characters";
    private static final String ERROR_MESSAGE_COUNTRY_LENGTH = "County must be between 2 and 60 characters";
    private static final String ERROR_MESSAGE_FLOW_UNIT_LENGTH = "Flow unit must be between 2 and 10 characters";
    private static final String ERROR_MESSAGE_TYPE_OF_GAS_LENGTH = "Type of Gas must be between 2 and 10 characters";
    private static final String ERROR_MESSAGE_POINT_TYPE_LENGTH = "Point type must be between 3 and 5 characters and must be either ENTRY or EXIT";

}
