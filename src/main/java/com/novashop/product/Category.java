package com.novashop.product;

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
