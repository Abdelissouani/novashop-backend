package com.novashop.support;

import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseProvider;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseType;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.RefreshMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base des tests d'intégration : toute l'application Spring démarre, avec un VRAI PostgreSQL embarqué
 * (pas de Docker nécessaire). Flyway crée le schéma et insère les données comme en production.
 * La base est remise à zéro après chaque classe de test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureEmbeddedDatabase(provider = DatabaseProvider.ZONKY, type = DatabaseType.POSTGRES,
        refresh = RefreshMode.AFTER_CLASS)
public abstract class AbstractIntegrationTest {

    /** Ids des produits insérés par V2__seed_data.sql. */
    protected static final long CASQUE = 1L;          // 899.00, stock 25
    protected static final long MONTRE = 3L;          // 1299.00, stock 3
    protected static final long ASPIRATEUR = 11L;     // stock 0
    protected static final long CLEAN_CODE = 15L;     // 390.00, stock 31

    @Autowired
    protected MockMvc mockMvc;
}
