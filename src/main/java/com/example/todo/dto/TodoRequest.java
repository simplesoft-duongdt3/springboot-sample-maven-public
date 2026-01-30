package com.example.todo.dto;

import com.example.todo.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) cho request tạo/cập nhật Todo.
 * 
 * <h2>Tại sao dùng DTO?</h2>
 * <ul>
 * <li><b>Tách biệt concerns</b>: Entity dùng cho database, DTO dùng cho
 * API</li>
 * <li><b>Bảo mật</b>: Không expose toàn bộ entity fields ra API</li>
 * <li><b>Flexibility</b>: Request/Response có thể khác với database schema</li>
 * <li><b>Validation</b>: Validate input trước khi xử lý</li>
 * <li><b>Versioning</b>: Dễ dàng thay đổi API mà không ảnh hưởng Entity</li>
 * </ul>
 * 
 * <h2>Validation Annotations:</h2>
 * <ul>
 * <li>{@code @NotBlank}: Không được null, empty, hoặc chỉ có whitespace</li>
 * <li>{@code @Size}: Giới hạn độ dài min/max</li>
 * <li>{@code @NotNull}: Không được null (nhưng có thể empty)</li>
 * <li>{@code @Email}: Phải là email hợp lệ</li>
 * <li>{@code @Min/@Max}: Giới hạn giá trị số</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TodoRequest {

    /**
     * Tiêu đề của todo.
     * Bắt buộc, từ 1-255 ký tự.
     */
    @NotBlank(message = "Title không được để trống")
    @Size(max = 255, message = "Title không được quá 255 ký tự")
    private String title;

    /**
     * Mô tả chi tiết của todo.
     * Không bắt buộc.
     */
    private String description;

    /**
     * Mức độ ưu tiên.
     * Nếu không truyền, mặc định là MEDIUM.
     */
    private Priority priority;

    /**
     * Trạng thái hoàn thành.
     * Nếu không truyền, mặc định là false.
     */
    private Boolean completed;
}
