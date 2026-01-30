package com.example.todo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Wrapper chuẩn hóa cho tất cả API responses.
 * 
 * <h2>Các kịch bản sử dụng:</h2>
 * <ul>
 * <li>Success: ApiResponse.success(data)</li>
 * <li>Created: ApiResponse.created(data)</li>
 * <li>Error: ApiResponse.error(status, message, errorCode, details)</li>
 * </ul>
 * 
 * @param <T> Kiểu dữ liệu của data
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API Response wrapper")
public record ApiResponse<T>(

        @Schema(description = "HTTP Status Code", example = "200") int status,

        @Schema(description = "Thông báo ngắn gọn", example = "Operation successful") String message,

        @Schema(description = "Dữ liệu trả về (null nếu lỗi)") T data,

        @Schema(description = "Mã lỗi nội bộ (null nếu thành công)", example = "TODO_NOT_FOUND") String errorCode,

        @Schema(description = "Thời điểm response", example = "2026-01-19T11:00:00") LocalDateTime timestamp) {

    // ===================== SUCCESS FACTORY METHODS =====================

    /**
     * Tạo response thành công với HTTP 200.
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "Operation successful", data, null, LocalDateTime.now());
    }

    /**
     * Tạo response thành công với message tùy chỉnh.
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(200, message, data, null, LocalDateTime.now());
    }

    /**
     * Tạo response cho HTTP 201 Created.
     */
    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(201, "Created successfully", data, null, LocalDateTime.now());
    }

    /**
     * Tạo response cho HTTP 204 No Content.
     */
    public static <T> ApiResponse<T> noContent() {
        return new ApiResponse<>(204, "Deleted successfully", null, null, LocalDateTime.now());
    }

    // ===================== ERROR FACTORY METHODS =====================

    /**
     * Tạo response lỗi.
     */
    public static <T> ApiResponse<T> error(int status, String message, String errorCode, T details) {
        return new ApiResponse<>(status, message, details, errorCode, LocalDateTime.now());
    }

    /**
     * Tạo response lỗi 400 Bad Request.
     */
    public static <T> ApiResponse<T> badRequest(String message, String errorCode, T details) {
        return new ApiResponse<>(400, message, details, errorCode, LocalDateTime.now());
    }

    /**
     * Tạo response lỗi 404 Not Found.
     */
    public static <T> ApiResponse<T> notFound(String message, String errorCode) {
        return new ApiResponse<>(404, message, null, errorCode, LocalDateTime.now());
    }

    /**
     * Tạo response lỗi 500 Internal Server Error.
     */
    public static <T> ApiResponse<T> internalError(String message) {
        return new ApiResponse<>(500, message, null, "INTERNAL_ERROR", LocalDateTime.now());
    }
}
