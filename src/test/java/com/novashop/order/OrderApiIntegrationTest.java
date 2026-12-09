package com.novashop.order;

import com.jayway.jsonpath.JsonPath;
import com.novashop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'intégration de bout en bout : vraie requête HTTP (MockMvc) → contrôleur → service → JPA → PostgreSQL.
 * Il vérifie que toutes les couches fonctionnent ensemble, y compris les transactions.
 */
class OrderApiIntegrationTest extends AbstractIntegrationTest {

    @Test
    void searchesProductsWithFilterSortAndPagination() throws Exception {
        mockMvc.perform(get("/api/products")
                        .param("category", "BOOKS")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].name").value("Effective Java"));

        mockMvc.perform(get("/api/products").param("search", "clean code"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(CLEAN_CODE));

        mockMvc.perform(get("/api/products").param("size", "5").param("page", "1"))
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalPages").value(4));
    }

    @Test
    void quoteAppliesThePromoCode() throws Exception {
        mockMvc.perform(post("/api/orders/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items": [{"productId": %d, "quantity": 2}], "promoCode": "moins50"}"""
                                .formatted(CLEAN_CODE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(780.00))
                .andExpect(jsonPath("$.discount").value(50.00))
                .andExpect(jsonPath("$.total").value(730.00))
                .andExpect(jsonPath("$.promoCode").value("MOINS50"));
    }

    @Test
    void placeOrderThenCancelRestoresTheStock() throws Exception {
        String body = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(CASQUE, 2, "BIENVENUE10")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.total").value(1618.20)) // 1798 - 10 %
                .andReturn().getResponse().getContentAsString();
        String reference = JsonPath.read(body, "$.reference");

        mockMvc.perform(get("/api/products/{id}", CASQUE)).andExpect(jsonPath("$.stock").value(23));

        mockMvc.perform(get("/api/orders"))
                .andExpect(jsonPath("$.content[*].reference", hasItem(reference)));

        mockMvc.perform(patch("/api/orders/{ref}/status", reference)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CANCELLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.nextStatuses.length()").value(0));

        mockMvc.perform(get("/api/products/{id}", CASQUE)).andExpect(jsonPath("$.stock").value(25));
    }

    /** La transaction est annulée : la montre (2 premiers articles OK) ne perd pas de stock. */
    @Test
    void insufficientStockRollsBackTheWholeOrder() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName": "Sara", "customerEmail": "sara@example.com",
                                 "shippingAddress": "Casablanca",
                                 "items": [{"productId": %d, "quantity": 2}, {"productId": %d, "quantity": 1}]}"""
                                .formatted(MONTRE, ASPIRATEUR)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(
                        "Stock insuffisant pour « Aspirateur robot Clean+ » : 0 disponible(s), 1 demandé(s)"));

        mockMvc.perform(get("/api/products/{id}", MONTRE)).andExpect(jsonPath("$.stock").value(3));
    }

    @Test
    void invalidOrderIsRejectedWithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName": "", "customerEmail": "pas-un-email", "shippingAddress": "Rabat",
                                 "items": []}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerName").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.errors.customerEmail").value("Email invalide"))
                .andExpect(jsonPath("$.errors.items").value("Le panier est vide"));
    }

    @Test
    void forbiddenStatusChangeReturns422() throws Exception {
        String body = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(CLEAN_CODE, 1, null)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String reference = JsonPath.read(body, "$.reference");

        mockMvc.perform(patch("/api/orders/{ref}/status", reference)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DELIVERED\"}"))
                .andExpect(status().isUnprocessableContent());
    }

    private static String orderJson(long productId, int quantity, String promoCode) {
        String code = promoCode == null ? "null" : "\"" + promoCode + "\"";
        return """
                {"customerName": "Sara Test", "customerEmail": "sara@example.com",
                 "shippingAddress": "12 rue des Tests, Casablanca",
                 "items": [{"productId": %d, "quantity": %d}], "promoCode": %s}"""
                .formatted(productId, quantity, code);
    }
}
