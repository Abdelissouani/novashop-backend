package com.novashop.product;

/** Catégories du catalogue. Un enum empêche toute catégorie inconnue d'entrer dans le système. */
public enum Category {
    ELECTRONICS("Électronique"),
    COMPUTERS("Informatique"),
    HOME("Maison"),
    SPORTS("Sport"),
    BOOKS("Livres"),
    FASHION("Mode");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
