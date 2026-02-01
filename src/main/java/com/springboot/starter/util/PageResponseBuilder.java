package com.springboot.starter.util;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Builder for standardized paginated API responses.
 * Centralizes response formatting to ensure consistency across endpoints.
 */
public class PageResponseBuilder {

    private PageResponseBuilder() {
        // Prevent instantiation
    }

    /**
     * Builds a standardized paginated response from a Page object.
     *
     * @param page the Spring Data Page object
     * @param <T>  the type of content in the page
     * @return ResponseEntity with standardized pagination response
     */
    public static <T> ResponseEntity<?> buildPageResponse(Page<T> page) {
        Map<String, Object> response = new HashMap<>();
        response.put("content", page.getContent());
        response.put("page", buildPageMetadata(page));
        return ResponseEntity.ok(response);
    }

    /**
     * Builds pagination metadata from a Page object.
     *
     * @param page the Spring Data Page object
     * @param <T>  the type of content in the page
     * @return Map containing pagination metadata
     */
    private static <T> Map<String, Object> buildPageMetadata(Page<T> page) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("size", page.getSize());
        metadata.put("totalElements", page.getTotalElements());
        metadata.put("totalPages", page.getTotalPages());
        metadata.put("number", page.getNumber());
        metadata.put("hasNext", page.hasNext());
        metadata.put("hasPrevious", page.hasPrevious());
        return metadata;
    }
}
