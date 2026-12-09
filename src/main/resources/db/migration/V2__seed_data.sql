-- Données de démonstration : catalogue et codes promo.

INSERT INTO products (name, description, category, price, stock)
VALUES ('Casque Bluetooth NovaSound', 'Casque sans fil à réduction de bruit active, 30 h d''autonomie.', 'ELECTRONICS', 899.00, 25),
       ('Enceinte portable Boom Mini', 'Enceinte étanche IPX7, son 360°, 12 h d''autonomie.', 'ELECTRONICS', 349.00, 40),
       ('Montre connectée Pulse 2', 'Suivi cardiaque, GPS intégré, notifications.', 'ELECTRONICS', 1299.00, 3),
       ('Écouteurs sans fil AirLite', 'Écouteurs intra-auriculaires, boîtier de charge USB-C.', 'ELECTRONICS', 459.00, 30),
       ('Ordinateur portable Zen 14', 'Ultrabook 14 pouces, 16 Go RAM, SSD 512 Go.', 'COMPUTERS', 8990.00, 4),
       ('Clavier mécanique Kraft', 'Clavier mécanique rétroéclairé, switches tactiles.', 'COMPUTERS', 690.00, 18),
       ('Souris ergonomique Flow', 'Souris verticale sans fil, 6 boutons programmables.', 'COMPUTERS', 299.00, 35),
       ('Écran 27 pouces UltraView', 'Écran IPS QHD 165 Hz, compatible HDR.', 'COMPUTERS', 3290.00, 7),
       ('Machine à café Barista', 'Machine expresso 15 bars avec buse vapeur.', 'HOME', 2490.00, 9),
       ('Lampe de bureau LED Halo', 'Lampe LED à intensité variable, port USB.', 'HOME', 249.00, 50),
       ('Aspirateur robot Clean+', 'Aspirateur robot avec cartographie et application mobile.', 'HOME', 3490.00, 0),
       ('Tapis de yoga Zen', 'Tapis antidérapant 6 mm, sangle de transport incluse.', 'SPORTS', 199.00, 60),
       ('Haltères réglables 20 kg', 'Paire d''haltères réglables de 2 à 20 kg.', 'SPORTS', 1190.00, 12),
       ('Gourde isotherme 750 ml', 'Gourde inox double paroi, 24 h froid / 12 h chaud.', 'SPORTS', 149.00, 80),
       ('Clean Code', 'Le guide de référence de Robert C. Martin sur le code lisible.', 'BOOKS', 390.00, 31),
       ('Effective Java', 'Les bonnes pratiques Java par Joshua Bloch, 3e édition.', 'BOOKS', 450.00, 38),
       ('Spring in Action', 'Apprendre Spring et Spring Boot par la pratique.', 'BOOKS', 420.00, 22),
       ('Sac à dos urbain 20 L', 'Sac à dos imperméable avec compartiment ordinateur.', 'FASHION', 490.00, 27),
       ('Sneakers Runner Blanc', 'Baskets légères en mesh respirant.', 'FASHION', 790.00, 15),
       ('Lunettes de soleil Polar', 'Verres polarisés, protection UV400.', 'FASHION', 350.00, 44);

INSERT INTO promotions (code, description, type, discount_value, minimum_amount, active)
VALUES ('BIENVENUE10', '10 % de réduction sur tout le panier', 'PERCENTAGE', 10, 0, TRUE),
       ('MOINS50', '50 MAD offerts dès 500 MAD d''achat', 'FIXED_AMOUNT', 50, 500, TRUE),
       ('VIP20', '20 % de réduction dès 2000 MAD d''achat', 'PERCENTAGE', 20, 2000, TRUE),
       ('ETE2024', 'Soldes d''été 2024 (terminées)', 'PERCENTAGE', 30, 0, FALSE);
