package com.novashop.common.exception;

/** Cas particulier de règle métier : on demande plus d'articles qu'il n'y en a en stock. */
public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String productName, int available, int requested) {
        super("Stock insuffisant pour « %s » : %d disponible(s), %d demandé(s)"
                .formatted(productName, available, requested));
    }
}
