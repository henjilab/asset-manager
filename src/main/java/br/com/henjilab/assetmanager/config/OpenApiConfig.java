package br.com.henjilab.assetmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI assetManagerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Asset Manager API")
                        .description("REST API for IT asset management — layered architecture, DTOs, Bean Validation and PostgreSQL")
                        .version("1.0.0"));
    }
}
