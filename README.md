# NovaShop — ecommerce-backend

API REST du mini e-commerce NovaShop : **Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL · Flyway**.

## Organisation du code

Un package par fonctionnalité, et dans chacun les trois couches classiques :

```
com.novashop
├── product/      Product, ProductRepository, ProductService, ProductController, dto/
├── promotion/    Promotion, PromotionRepository, PromotionService, PromotionController
│   └── discount/ DiscountStrategy (interface) + PercentageDiscountStrategy, FixedAmountDiscountStrategy, DiscountCalculator
├── order/        Order, OrderLine, OrderStatus, OrderRepository, OrderService, OrderController, dto/
└── common/       exceptions, GlobalExceptionHandler, PageResponse, configuration (CORS, Swagger)
```

```
HTTP → Controller (traduit HTTP, valide l'entrée) → Service (règles métier, @Transactional) → Repository (base) → PostgreSQL
```

## API

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/products?search=&category=&page=&size=&sort=price,asc` | Recherche paginée |
| GET | `/api/products/{id}` | Un produit |
| GET | `/api/products/categories` | Catégories |
| POST / PUT / DELETE | `/api/products[/{id}]` | Gestion des produits |
| GET | `/api/promotions` | Codes promo actifs |
| POST | `/api/orders/quote` | Totaux d'un panier (avec code promo) |
| POST | `/api/orders` | Passer une commande |
| GET | `/api/orders` | Liste paginée des commandes |
| GET | `/api/orders/{reference}` | Détail d'une commande |
| PATCH | `/api/orders/{reference}/status` | Changer le statut |

Swagger : http://localhost:8080/swagger-ui.html · Santé : http://localhost:8080/actuator/health

## Lancer

```bash
./mvnw spring-boot:test-run   # sans rien installer : PostgreSQL embarqué + API sur le port 8080
./mvnw spring-boot:run        # avec un PostgreSQL existant (variables DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD)
docker compose up --build     # PostgreSQL + API dans Docker
```

## Tests

```bash
./mvnw test
```

38 tests : unitaires (JUnit 5, AssertJ), Mockito, couche web (`@WebMvcTest`) et intégration (`@SpringBootTest`
sur un vrai PostgreSQL embarqué).

## Déploiement (Render)

`render.yaml` décrit une base PostgreSQL et le service Docker. Render > New > Blueprint > ce dépôt,
puis renseigner `CORS_ALLOWED_ORIGINS` avec l'URL du frontend.
