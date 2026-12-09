package com.novashop.product;

import com.novashop.common.exception.ResourceNotFoundException;
import com.novashop.product.dto.ProductRequest;
import com.novashop.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier des produits.
 *
 * <p><b>Injection par constructeur</b> : Spring voit que le constructeur demande un ProductRepository
 * et lui passe le bean correspondant. Pas de {@code @Autowired} nécessaire, le champ est {@code final},
 * et on peut tester la classe sans Spring : {@code new ProductService(mockRepository)}.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String search, Category category, Pageable pageable) {
        String text = search == null ? "" : search.trim();
        return productRepository.search(text, category, pageable).map(ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return ProductResponse.from(findEntity(id));
    }

    /**
     * Renvoie l'entité elle-même (et non un DTO) : utilisé par OrderService, qui doit modifier le stock.
     * Dans une transaction, l'entité est « managed » : ses modifications sont enregistrées automatiquement au commit.
     */
    public Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(request.name(), request.description(), request.category(),
                request.price(), request.stock());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findEntity(id);
        product.update(request.name(), request.description(), request.category(), request.price(), request.stock());
        // Pas besoin d'appeler save() : Hibernate détecte la modification ("dirty checking") et fait l'UPDATE au commit.
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findEntity(id));
    }
}
