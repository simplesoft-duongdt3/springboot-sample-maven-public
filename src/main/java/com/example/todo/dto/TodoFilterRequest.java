package com.example.todo.dto;

import com.example.todo.entity.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder; // Still needed if referenced elsewhere or for clean diff
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * DTO cho filter request với hỗ trợ paging và sorting.
 * 
 * <h2>Filter Fields:</h2>
 * <ul>
 * <li>title: LIKE search (case-insensitive)</li>
 * <li>priority: Exact match (LOW, MEDIUM, HIGH)</li>
 * <li>completed: Exact match (true/false)</li>
 * <li>fromDate: >= createdAt</li>
 * <li>toDate: <= createdAt</li>
 * </ul>
 * 
 * <h2>Paging:</h2>
 * <ul>
 * <li>page: Page number (0-indexed, default: 0)</li>
 * <li>size: Page size (default: 10)</li>
 * </ul>
 * 
 * <h2>Sorting:</h2>
 * <ul>
 * <li>sortBy: Field to sort by (default: createdAt)</li>
 * <li>sortDirection: ASC or DESC (default: DESC)</li>
 * </ul>
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Filter request với paging và sorting")
@EqualsAndHashCode(callSuper = true)
public class TodoFilterRequest extends BaseFilterRequest {

    // ===================== FILTER FIELDS =====================

    @Schema(description = "Tìm kiếm theo title (LIKE, case-insensitive)", example = "Spring")
    private String title;

    @Schema(description = "Lọc theo priority", example = "HIGH")
    private Priority priority;

    @Schema(description = "Lọc theo trạng thái hoàn thành", example = "false")
    private Boolean completed;

    @Schema(description = "Lọc từ ngày (createdAt >= fromDate)", example = "2026-01-01T00:00:00")
    private LocalDateTime fromDate;

    @Schema(description = "Lọc đến ngày (createdAt <= toDate)", example = "2026-12-31T23:59:59")
    private LocalDateTime toDate;

    /**
     * Validate và normalize các giá trị.
     */
    @Override
    public void normalize() {
        // Normalize base fields (paging, sorting)
        super.normalize();

        // Normalize specific fields
        if (title != null) {
            title = title.trim().toLowerCase();
        }
    }
}
