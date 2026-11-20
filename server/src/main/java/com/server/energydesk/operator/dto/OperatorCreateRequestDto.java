package com.server.energydesk.operator.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record OperatorCreateRequestDto(
        @NotBlank(message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        @Length(min = 3, max = 255, message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        String companyName,
        @NotBlank(message = ERROR_MESSAGE_ADDRESS_LENGTH)
        @Length(min = 5, max = 255, message = ERROR_MESSAGE_ADDRESS_LENGTH)
        String address,
        @NotBlank(message = ERROR_MESSAGE_EMAIL)
        @Email(message = ERROR_MESSAGE_EMAIL)
        String email,
        @NotBlank(message = ERROR_MESSAGE_PHONE_LENGTH)
        @Length(min = 3, max = 16, message = ERROR_MESSAGE_PHONE_LENGTH)
        String phone
) {

    private static final String ERROR_MESSAGE_COMPANY_NAME_LENGTH = "Company name must be between 3 and 255 characters";
    private static final String ERROR_MESSAGE_ADDRESS_LENGTH = "Address must be between 5 and 255 characters";
    private static final String ERROR_MESSAGE_EMAIL = "Email should not be null or empty and well formed e.g: info@example.com";
    private static final String ERROR_MESSAGE_PHONE_LENGTH = "Phone number must be between 3 and 16 characters";

}
