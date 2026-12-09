package com.novashop.common.exception;

/**
 * Levée quand une règle métier est violée (code promo invalide, transition de statut interdite...).
 * Traduite en HTTP 422 (Unprocessable Content) : la requête est bien formée, mais le métier la refuse.
 *
 * <p>C'est une RuntimeException : Spring annule automatiquement la transaction en cours (rollback).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
