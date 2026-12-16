package com.server.energydesk.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI energyDeskOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("EnergyDesk API")
                        .version("1.0.0")
                        .description("Energy capacity auction platform")
                        .contact(new Contact().name("Ugesh Malempati").url("https://www.linkedin.com/in/ugesh-malempati-85249525b"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
