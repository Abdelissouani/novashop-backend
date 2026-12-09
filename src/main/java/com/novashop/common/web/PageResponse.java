package com.novashop.common.web;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Réponse paginée envoyée au client. On ne renvoie pas directement l'objet Page de Spring Data :
 * son format JSON n'est pas un contrat stable. Ce record est notre contrat d'API.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
