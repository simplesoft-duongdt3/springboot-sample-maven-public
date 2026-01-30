package com.example.todo.exception;

import com.example.todo.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler cho toàn bộ ứng dụng.
 * 
 * <h2>@RestControllerAdvice:</h2>
 * <p>
 * Kết hợp @ControllerAdvice + @ResponseBody. Các @ExceptionHandler methods
 * sẽ tự động convert return value thành JSON response.
 * </p>
 * 
 * <h2>Exception Handling Strategy:</h2>
 * <ul>
 * <li>Catch exceptions ở một nơi tập trung</li>
 * <li>Return consistent error response format (ApiResponse)</li>
 * <li>Log errors để debug</li>
 * <li>Hide internal errors từ client (security)</li>
 * </ul>
 * 
 * @author Example Team
 * @version 2.0.0
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle RuntimeException (bao gồm "not found" errors).
     * 
     * @param ex Exception
     * @return ApiResponse với HTTP 404
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException ex) {
        log.error("RuntimeException: {}", ex.getMessage());

        ApiResponse<Void> response = ApiResponse.notFound(
                ex.getMessage(),
                ErrorCode.TODO_NOT_FOUND.getCode());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handle validation errors từ @Valid annotation.
     * 
     * <p>
     * Khi request body không pass validation (e.g., @NotBlank, @Size),
     * Spring ném MethodArgumentNotValidException. Handler này sẽ
     * extract các field errors và trả về cho client.
     * </p>
     * 
     * @param ex Validation exception
     * @return ApiResponse với HTTP 400 và danh sách field errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        log.error("Validation error: {}", ex.getMessage());

        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiResponse<Map<String, String>> response = ApiResponse.badRequest(
                "Validation failed",
                ErrorCode.VALIDATION_ERROR.getCode(),
                fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle tất cả các exceptions khác (fallback handler).
     * 
     * <p>
     * Đây là safety net để đảm bảo không có exception nào bị leak
     * ra client dưới dạng raw stack trace.
     * </p>
     * 
     * @param ex Exception
     * @return ApiResponse với HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);

        ApiResponse<Void> response = ApiResponse.internalError("An unexpected error occurred");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
