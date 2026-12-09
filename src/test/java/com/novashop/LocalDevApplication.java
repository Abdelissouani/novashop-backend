package com.novashop;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.SpringApplication;

import java.io.IOException;

/**
 * Lance NovaShop en local SANS installer PostgreSQL ni Docker : un vrai serveur PostgreSQL embarqué
 * (binaires Zonky) démarre sur le port 54329, Flyway crée le schéma + les données de démo, puis l'API démarre.
 *
 * <pre>./mvnw spring-boot:test-run</pre>
 *
 * Placé dans src/test : ce code de confort ne part jamais dans le jar de production.
 */
public final class LocalDevApplication {

    private LocalDevApplication() {
    }

    public static void main(String[] args) throws IOException {
        EmbeddedPostgres postgres = EmbeddedPostgres.builder().setPort(54329).start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                postgres.close();
            } catch (IOException ignored) {
                // arrêt de la JVM : rien à faire
            }
        }));
        System.setProperty("spring.datasource.url", postgres.getJdbcUrl("postgres", "postgres"));
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "postgres");
        SpringApplication.run(NovaShopApplication.class, args);
    }
}
