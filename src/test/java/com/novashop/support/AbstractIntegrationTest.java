package com.novashop.support;

import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseProvider;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseType;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase.RefreshMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureEmbeddedDatabase(provider = DatabaseProvider.ZONKY, type = DatabaseType.POSTGRES,
        refresh = RefreshMode.AFTER_CLASS)
public abstract class AbstractIntegrationTest {
    protected static final long CASQUE = 1L;
    protected static final long MONTRE = 3L;
    protected static final long ASPIRATEUR = 11L;
    protected static final long CLEAN_CODE = 15L;

    @Autowired
    protected MockMvc mockMvc;
}
