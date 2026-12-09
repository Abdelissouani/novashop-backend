package com.novashop.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Exemple de déclaration d'un bean avec {@code @Configuration} + {@code @Bean} : on crée nous-mêmes l'objet,
 * et Spring le gère (une seule instance, injectable partout). Utile pour les classes qu'on ne peut pas annoter
 * (ici une classe de la librairie Swagger).
 *
 * <p>Documentation interactive : http://localhost:8080/swagger-ui.html
 */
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
