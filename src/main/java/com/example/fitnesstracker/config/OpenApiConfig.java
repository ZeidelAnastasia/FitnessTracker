package com.example.fitnesstracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fitnessTrackerOpenAPI(){
        return new OpenAPI().info(new Info()
                .title("Fitness Tracker API")
                .description("API for tracking fitness activity")
                .version("1.0")
        );
    }
}
