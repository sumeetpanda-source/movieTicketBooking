package com.example.movieTicketBooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for REST API documentation
 */
@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("XYZ Movie Ticket Booking Platform API")
                        .version("1.0.0")
                        .description("REST API for movie ticket booking platform supporting B2B and B2C operations")
                        .contact(new Contact()
                                .name("API Support")
                                .url("https://xyz-booking.com/support")
                                .email("api-support@xyz-booking.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("https://api.asia.xyz-booking.com/v1")
                                .description("Asia Pacific Production"),
                        new Server()
                                .url("https://api.emea.xyz-booking.com/v1")
                                .description("Europe, Middle East, Africa Production"),
                        new Server()
                                .url("https://api.amer.xyz-booking.com/v1")
                                .description("Americas Production"),
                        new Server()
                                .url("https://staging.xyz-booking.com/v1")
                                .description("Staging Environment"),
                        new Server()
                                .url("http://localhost:8080/v1")
                                .description("Local Development")));
    }
}
