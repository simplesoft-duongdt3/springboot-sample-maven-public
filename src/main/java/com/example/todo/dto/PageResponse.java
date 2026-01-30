package com.example.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Wrapper cho paginated responses.
 * 
 * <h2>Sử dụng:</h2>
 * 
 * <pre>
 * Page&lt;Todo&gt; page = repository.findAll(pageable);
 * PageResponse&lt;TodoResponse&gt; response = PageResponse.fromPage(
 *         page.map(TodoResponse::fromEntity));
 * </pre>
 * 
 * @param <T> Kiểu dữ liệu của content items
 */
@Schema(description = "Paginated response wrapper")
public record PageResponse<T>(

        @Schema(description = "Danh sách items trong page") List<T> content,

        @Schema(description = "Số trang hiện tại (0-indexed)", example = "0") int pageNo,

        @Schema(description = "Kích thước trang", example = "10") int pageSize,

        @Schema(description = "Tổng số elements", example = "100") long totalElements,

        @Schema(description = "Tổng số trang", example = "10") int totalPages,

        @Schema(description = "Có phải trang cuối không", example = "false") boolean last) {

    /**
     * Tạo PageResponse từ Spring Data Page.
     * 
     * @param page Spring Data Page object
     * @return PageResponse
     */
    public static <T> PageResponse<T> fromPage(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }

    /**
     * Kiểm tra có phải trang đầu tiên không.
     */
    public boolean isFirst() {
        return pageNo == 0;
    }

    /**
     * Kiểm tra có content không.
     */
    public boolean hasContent() {
        return content != null && !content.isEmpty();
    }

    /**
     * Số lượng elements trong page hiện tại.
     */
    public int numberOfElements() {
        return content != null ? content.size() : 0;
    }
}
