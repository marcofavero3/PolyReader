package com.polyreader.application.dto.response;

import java.util.List;

/**
 * Wrapper de paginação compatível com o frontend Angular.
 * Estrutura: { content, totalElements, totalPages, size, number }
 */
public record PageResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int size,
        int number
) {
    public static <T> PageResponse<T> of(List<T> content, int page, int size,
                                          long totalElements) {
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        return new PageResponse<>(content, totalElements, totalPages, size, page);
    }

    /** Para quando já temos todos os elementos sem paginação real. */
    public static <T> PageResponse<T> ofAll(List<T> content, int page, int size) {
        return of(content, page, size, content.size());
    }
}
