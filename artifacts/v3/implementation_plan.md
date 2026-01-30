# ApiResponse & PageResponse Wrappers

## Mục tiêu

Triển khai cấu trúc response chuẩn hóa:
- ✅ `ApiResponse<T>` - Wrapper cho tất cả API responses
- ✅ `PageResponse<T>` - Wrapper cho paginated responses
- ✅ Tích hợp với `GlobalExceptionHandler`

---

## Proposed Changes

### 1. Response DTOs

#### [NEW] [ApiResponse.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/dto/ApiResponse.java)

```java
public record ApiResponse<T>(
    int status,
    String message,
    T data,
    String errorCode,
    LocalDateTime timestamp
) {
    public static <T> ApiResponse<T> success(T data) { ... }
    public static <T> ApiResponse<T> error(int status, String message, String errorCode, T details) { ... }
}
```

#### [NEW] [PageResponse.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/dto/PageResponse.java)

```java
public record PageResponse<T>(
    List<T> content,
    int pageNo,
    int pageSize,
    long totalElements,
    int totalPages,
    boolean last
) {
    public static <T> PageResponse<T> fromPage(Page<T> page) { ... }
}
```

---

### 2. Error Codes

#### [NEW] [ErrorCode.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/exception/ErrorCode.java)

Enum định nghĩa mã lỗi nội bộ:
- `TODO_NOT_FOUND`
- `VALIDATION_ERROR`
- `INTERNAL_ERROR`

---

### 3. Exception Handler Update

#### [MODIFY] [GlobalExceptionHandler.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/exception/GlobalExceptionHandler.java)

Update to return `ApiResponse` instead of `Map<String, Object>`.

---

### 4. Controller Updates

#### [MODIFY] [TodoController.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/controller/TodoController.java)

Wrap responses với `ApiResponse.success()` và `PageResponse.fromPage()`.

---

## Response Examples

**Success:**
```json
{
  "status": 200,
  "message": "Operation successful",
  "data": { "id": 1, "title": "Learn Spring" },
  "errorCode": null,
  "timestamp": "2026-01-19T11:00:00"
}
```

**Error (Validation):**
```json
{
  "status": 400,
  "message": "Validation failed",
  "data": { "title": "Title is required" },
  "errorCode": "VALIDATION_ERROR",
  "timestamp": "2026-01-19T11:00:00"
}
```

---

## Verification Plan

1. Run unit tests: `mvn clean test`
2. Run Python test script
3. Verify Swagger UI responses
