package com.server.energydesk.networkpoint.dto;

import com.server.energydesk.networkpoint.entity.NetworkPointType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

@Schema(description = "Request payload for registering a gas network entry or exit point")
public record NetworkPointCreateRequestDto(
    @NotBlank(message = ERROR_MESSAGE_NAME_LENGTH)
    @Length(min = 5, max = 255, message = ERROR_MESSAGE_NAME_LENGTH)
    @Schema(description = "Business name or identifier of the network point", example = "Leipzig Entry Terminal", minLength = 5, maxLength = 255, requiredMode = Schema.RequiredMode.REQUIRED)
    String name,
    @NotBlank(message = ERROR_MESSAGE_COUNTRY_LENGTH)
    @Length(min = 2, max = 60, message = ERROR_MESSAGE_COUNTRY_LENGTH)
    @Schema(description = "Country in which the network point is located", example = "Germany", minLength = 2, maxLength = 60, requiredMode = Schema.RequiredMode.REQUIRED)
    String country,
    @NotBlank(message = ERROR_MESSAGE_FLOW_UNIT_LENGTH)
    @Length(min = 2, max = 10, message = ERROR_MESSAGE_FLOW_UNIT_LENGTH)
    @Schema(description = "Unit used to express gas flow capacity at the point", example = "kWh/h", minLength = 2, maxLength = 10, requiredMode = Schema.RequiredMode.REQUIRED)
    String flowUnit,
    @NotBlank(message = ERROR_MESSAGE_TYPE_OF_GAS_LENGTH)
    @Length(min = 2, max = 10, message = ERROR_MESSAGE_TYPE_OF_GAS_LENGTH)
    @Schema(description = "Gas quality or market designation handled at the point", example = "H-gas", minLength = 2, maxLength = 10, requiredMode = Schema.RequiredMode.REQUIRED)
    String typeOfGas,
    @NotNull(message = ERROR_MESSAGE_POINT_TYPE_LENGTH)
    @Schema(description = "Point direction: ENTRY accepts gas into the network; EXIT delivers gas out of the network", example = "ENTRY", allowableValues = {"ENTRY", "EXIT"}, requiredMode = Schema.RequiredMode.REQUIRED)
    NetworkPointType pointType
) {
    private static final String ERROR_MESSAGE_NAME_LENGTH = "Name must be between 5 and 255 characters";
    private static final String ERROR_MESSAGE_COUNTRY_LENGTH = "County must be between 2 and 60 characters";
    private static final String ERROR_MESSAGE_FLOW_UNIT_LENGTH = "Flow unit must be between 2 and 10 characters";
    private static final String ERROR_MESSAGE_TYPE_OF_GAS_LENGTH = "Type of Gas must be between 2 and 10 characters";
    private static final String ERROR_MESSAGE_POINT_TYPE_LENGTH = "Point type must be between 3 and 5 characters and must be either ENTRY or EXIT";

}
