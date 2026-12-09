package com.novashop.product;

import com.novashop.common.exception.ResourceNotFoundException;
import com.novashop.product.dto.ProductResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de la couche web SEULE ({@code @WebMvcTest}) : Spring ne démarre que les contrôleurs, la sérialisation JSON,
 * la validation et le GlobalExceptionHandler. Le service est remplacé par un mock Mockito ({@code @MockitoBean}).
 * On vérifie le contrat HTTP : URL, codes de statut, JSON, messages d'erreur.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void returnsAProductAsJson() throws Exception {
        when(productService.getById(15L)).thenReturn(new ProductResponse(15L, "Clean Code", "Livre",
                Category.BOOKS, "Livres", new BigDecimal("390.00"), 31));

        mockMvc.perform(get("/api/products/15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clean Code"))
                .andExpect(jsonPath("$.categoryLabel").value("Livres"))
                .andExpect(jsonPath("$.price").value(390.00));
    }

    @Test
    void returns404WhenTheProductDoesNotExist() throws Exception {
        when(productService.getById(999L)).thenThrow(new ResourceNotFoundException("Produit introuvable : 999"));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produit introuvable : 999"));
    }

    @Test
    void createReturns201WithLocationHeader() throws Exception {
        when(productService.create(any())).thenReturn(new ProductResponse(21L, "Gourde", null,
                Category.SPORTS, "Sport", new BigDecimal("99.00"), 10));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Gourde", "category": "SPORTS", "price": 99.00, "stock": 10}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/products/21"))
                .andExpect(jsonPath("$.id").value(21));
    }

    @Test
    void invalidProductIsRejectedWith400AndFieldErrors() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "category": "SPORTS", "price": -5, "stock": 10}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.errors.price").value("Le prix doit être positif"));

        verify(productService, never()).create(any()); // le service n'est jamais appelé
    }
}
