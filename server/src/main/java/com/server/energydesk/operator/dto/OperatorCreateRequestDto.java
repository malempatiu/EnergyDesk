package com.server.energydesk.operator.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record OperatorCreateRequestDto(
        @NotBlank(message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        @Length(min = 5, max = 255, message = ERROR_MESSAGE_COMPANY_NAME_LENGTH)
        String companyName,
        @NotBlank(message = ERROR_MESSAGE_COUNTRY_LENGTH)
        @Length(min = 2, max = 255, message = ERROR_MESSAGE_COUNTRY_LENGTH)
        String country,
        @NotBlank(message = ERROR_MESSAGE_EMAIL)
        @Email(message = ERROR_MESSAGE_EMAIL)
        String email
) {

    private static final String ERROR_MESSAGE_COMPANY_NAME_LENGTH = "Company name must be between 5 and 255 characters";

    private static final String ERROR_MESSAGE_COUNTRY_LENGTH = "Country must be between 2 and 255 characters";

    private static final String ERROR_MESSAGE_EMAIL = "Email should not be null or empty and well formed e.g: info@example.com";

}
