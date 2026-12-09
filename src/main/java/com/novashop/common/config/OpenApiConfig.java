package com.novashop.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI novaShopOpenApi() {
        return new OpenAPI().info(new Info()
                .title("NovaShop API")
                .version("1.0.0")
                .description("Mini e-commerce : produits, codes promo et commandes."));
    }
}
