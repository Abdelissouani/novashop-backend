package com.novashop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de NovaShop.
 *
 * <p>{@code @SpringBootApplication} regroupe trois annotations :
 * <ul>
 *   <li>{@code @Configuration} : cette classe peut déclarer des beans ;</li>
 *   <li>{@code @EnableAutoConfiguration} : Spring Boot configure automatiquement ce qu'il trouve dans le classpath
 *       (serveur web, DataSource, JPA, Flyway...) ;</li>
 *   <li>{@code @ComponentScan} : Spring cherche les classes annotées ({@code @Service}, {@code @RestController}...)
 *       dans ce package et ses sous-packages, et les enregistre comme beans.</li>
 * </ul>
 *
 * <p>Organisation : un package par fonctionnalité (product, promotion, order), et dans chacun
 * les trois couches classiques Controller → Service → Repository.
 */
@SpringBootApplication
public class NovaShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovaShopApplication.class, args);
    }
}
