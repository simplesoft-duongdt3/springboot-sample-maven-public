package com.example.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Base class cho các filter request có hỗ trợ paging và sorting.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseFilterRequest {

    // ===================== PAGING =====================

    @Schema(description = "Số trang (0-indexed)", example = "0", defaultValue = "0")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "Kích thước trang", example = "10", defaultValue = "10")
    @Builder.Default
    private Integer size = 10;

    // ===================== SORTING =====================

    @Schema(description = "Trường để sort", example = "createdAt", defaultValue = "createdAt")
    @Builder.Default
    private String sortBy = "createdAt";

    @Schema(description = "Hướng sort", example = "DESC", defaultValue = "DESC", allowableValues = { "ASC", "DESC" })
    @Builder.Default
    private String sortDirection = "DESC";

    /**
     * Validate và normalize các giá trị paging/sorting.
     */
    public void normalize() {
        if (page == null || page < 0) {
            page = 0;
        }
        if (size == null || size <= 0) {
            size = 10;
        }
        if (size > 100) {
            size = 100; // Max page size
        }
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "createdAt";
        }
        if (sortDirection == null
                || (!sortDirection.equalsIgnoreCase("ASC") && !sortDirection.equalsIgnoreCase("DESC"))) {
            sortDirection = "DESC";
        }
    }
}
