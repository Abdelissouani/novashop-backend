package com.novashop.product;

import com.novashop.common.web.PageResponse;
import com.novashop.product.dto.CategoryResponse;
import com.novashop.product.dto.ProductRequest;
import com.novashop.product.dto.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

/**
 * API REST des produits. Le contrôleur ne fait que traduire HTTP ↔ appels au service :
 * aucune logique métier ici.
 *
 * <pre>
 * GET    /api/products?search=clean&category=BOOKS&page=0&size=12&sort=price,asc
 * GET    /api/products/{id}
 * GET    /api/products/categories
 * POST   /api/products          → 201 Created + en-tête Location
 * PUT    /api/products/{id}
 * DELETE /api/products/{id}     → 204 No Content
 * </pre>
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** Spring construit l'objet Pageable à partir des paramètres ?page=&size=&sort= de l'URL. */
    @GetMapping
    public PageResponse<ProductResponse> search(@RequestParam(required = false) String search,
                                                @RequestParam(required = false) Category category,
                                                @PageableDefault(size = 12, sort = "name") Pageable pageable) {
        return PageResponse.from(productService.search(search, category, pageable));
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return Arrays.stream(Category.values()).map(CategoryResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
