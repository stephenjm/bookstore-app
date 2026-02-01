package com.springboot.starter.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Utility for normalizing and validating pagination requests.
 * Centralizes pagination logic to avoid duplication across controllers.
 */
public class PaginationUtils {

    private PaginationUtils() {
        // Prevent instantiation
    }

    /**
     * Normalizes a pageable request to enforce default and maximum page sizes.
     *
     * @param pageable the original pageable request
     * @return normalized pageable with validated size
     */
    public static Pageable normalizePage(Pageable pageable) {
        int size = pageable.getPageSize();

        // If size is invalid or too small, use default
        if (size <= 0) {
            return createPageable(
                pageable.getPageNumber(),
                AppConstants.DEFAULT_PAGE_SIZE,
                pageable.getSort()
            );
        }

        // If size exceeds maximum, cap it
        if (size > AppConstants.MAX_PAGE_SIZE) {
            return createPageable(
                pageable.getPageNumber(),
                AppConstants.MAX_PAGE_SIZE,
                pageable.getSort()
            );
        }

        // Size is valid
        return pageable;
    }

    /**
     * Helper to create PageRequest with proper handling of Sort.
     *
     * @param pageNumber the page number (0-based)
     * @param pageSize   the page size
     * @param sort       the sort criteria
     * @return new PageRequest
     */
    private static Pageable createPageable(int pageNumber, int pageSize, Sort sort) {
        if (sort.isSorted()) {
            return PageRequest.of(pageNumber, pageSize, sort);
        }
        return PageRequest.of(pageNumber, pageSize);
    }
}
