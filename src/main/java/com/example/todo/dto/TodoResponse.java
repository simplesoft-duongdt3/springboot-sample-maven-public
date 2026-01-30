package com.example.todo.dto;

import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) cho response trả về client.
 * 
 * <h2>Serializable:</h2>
 * <p>
 * Response DTO implement Serializable để hỗ trợ Redis caching.
 * Khi cache response, Redis cần serialize object thành bytes.
 * </p>
 * 
 * <h2>Static Factory Method:</h2>
 * <p>
 * Method {@link #fromEntity(Todo)} giúp convert Entity sang DTO.
 * Đây là pattern phổ biến để tách logic conversion.
 * </p>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TodoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID của todo.
     */
    private Long id;

    /**
     * Tiêu đề của todo.
     */
    private String title;

    /**
     * Mô tả chi tiết.
     */
    private String description;

    /**
     * Trạng thái hoàn thành.
     */
    private Boolean completed;

    /**
     * Mức độ ưu tiên.
     */
    private Priority priority;

    /**
     * Thời điểm tạo.
     */
    private LocalDateTime createdAt;

    /**
     * Thời điểm cập nhật gần nhất.
     */
    private LocalDateTime updatedAt;

    /**
     * Static factory method: Convert từ Entity sang DTO.
     * 
     * <h3>Tại sao dùng static factory method?</h3>
     * <ul>
     * <li>Naming: Tên method mô tả rõ ràng mục đích</li>
     * <li>Flexibility: Có thể return cached instances nếu cần</li>
     * <li>Readability: Code gọn hơn so với constructor</li>
     * </ul>
     * 
     * @param todo Entity cần convert
     * @return TodoResponse DTO
     */
    public static TodoResponse fromEntity(Todo todo) {
        if (todo == null) {
            return null;
        }

        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.getCompleted())
                .priority(todo.getPriority())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }
}
