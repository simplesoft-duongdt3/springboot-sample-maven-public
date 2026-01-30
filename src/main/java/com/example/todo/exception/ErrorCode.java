package com.example.todo.exception;

/**
 * Enum định nghĩa các mã lỗi nội bộ.
 * 
 * <h2>Naming Convention:</h2>
 * <ul>
 * <li>ENTITY_ACTION: TODO_NOT_FOUND, USER_ALREADY_EXISTS</li>
 * <li>VALIDATION: VALIDATION_ERROR, INVALID_INPUT</li>
 * <li>SYSTEM: INTERNAL_ERROR, SERVICE_UNAVAILABLE</li>
 * </ul>
 */
public enum ErrorCode {

    // ===================== TODO ERRORS =====================
    TODO_NOT_FOUND("Todo không tồn tại"),
    TODO_ALREADY_EXISTS("Todo đã tồn tại"),

    // ===================== VALIDATION ERRORS =====================
    VALIDATION_ERROR("Dữ liệu không hợp lệ"),
    INVALID_INPUT("Input không đúng format"),
    INVALID_DATE_RANGE("fromDate phải nhỏ hơn toDate"),

    // ===================== SYSTEM ERRORS =====================
    INTERNAL_ERROR("Lỗi hệ thống"),
    SERVICE_UNAVAILABLE("Dịch vụ không khả dụng"),
    DATABASE_ERROR("Lỗi cơ sở dữ liệu");

    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Lấy mã lỗi dạng String.
     */
    public String getCode() {
        return this.name();
    }
}
