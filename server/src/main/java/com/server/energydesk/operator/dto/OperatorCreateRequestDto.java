package com.server.energydesk.operator.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

@Schema(description = "Request payload for registering a new network operator")
public record OperatorCreateRequestDto(
        @NotBlank(message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        @Length(min = 3, max = 255, message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        @Schema(
            description = "Registered company name of the operator",
            example = "GTN GmbH",
            requiredMode = Schema.RequiredMode.REQUIRED
        )
        String companyName,
        @NotBlank(message = ERROR_MESSAGE_ADDRESS_LENGTH)
        @Length(min = 5, max = 255, message = ERROR_MESSAGE_ADDRESS_LENGTH)
        @Schema(
            description = "Business address of the operator",
            example = "Hauptstraße 15, Leipzig, Germany",
            requiredMode = Schema.RequiredMode.REQUIRED
        )
        String address,
        @NotBlank(message = ERROR_MESSAGE_EMAIL)
        @Email(message = ERROR_MESSAGE_EMAIL)
        @Schema(
            description = "Contact email address",
            example = "info@gtn.de",
            format = "email",
            requiredMode = Schema.RequiredMode.REQUIRED
        )
        String email,
        @NotBlank(message = ERROR_MESSAGE_PHONE_LENGTH)
        @Length(min = 3, max = 16, message = ERROR_MESSAGE_PHONE_LENGTH)
        @Schema(
            description = "Contact phone number",
            example = "+49301234567",
            requiredMode = Schema.RequiredMode.REQUIRED
        )
        String phone
) {

    private static final String ERROR_MESSAGE_COMPANY_NAME_LENGTH = "Company name must be between 3 and 255 characters";
    private static final String ERROR_MESSAGE_ADDRESS_LENGTH = "Address must be between 5 and 255 characters";
    private static final String ERROR_MESSAGE_EMAIL = "Email should not be null or empty and well formed e.g: info@example.com";
    private static final String ERROR_MESSAGE_PHONE_LENGTH = "Phone number must be between 3 and 16 characters";

}
