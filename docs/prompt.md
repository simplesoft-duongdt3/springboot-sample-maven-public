Xây dựng 1 spring boot 3, maven, flyway, posgrest service
+ Quản lý todo list: CRUD (Create, Read, Update, Delete) API
+ Migration cấu trúc db bằng Flyway, migration master data bằng Flyway
+ Caching bằng Redis
+ Docker, Docker compose
+ Update readme

=> Mục đích để hướng dẫn cho các fresher học viên, nên cần có tài liệu chi tiết về kiến trúc hệ thống, các thư viện



------------
+ Spring Boot 3.5.9
+ Java 21
+ Swagger
+ Unit test with JUnit 5, 100% coverage

--------------
Sử dụng Naming Convention theo Timestamp (Quan trọng nhất)
Thay vì đặt tên file kiểu số thứ tự tăng dần (V1__, V2__), hãy sử dụng Timestamp (Thời gian hiện tại). Điều này giúp giảm thiểu 90% khả năng xung đột version khi nhiều người cùng tạo migration ở các nhánh (branch) khác nhau.

Format gợi ý: V202601191030__create_users_table.sql (NămThángNgàyGiờPhút)

Lợi ích: Hai người làm việc song song ít khi tạo file cùng một giây, giúp tránh việc phải sửa lại số thứ tự khi merge code.


--------------
Triển khai API filter bằng cách sử dụng Manual DTO + Specification. Phương pháp này được coi là "chuẩn mực" khi bạn muốn kiểm soát hoàn toàn logic lọc, hỗ trợ validation chặt chẽ và không muốn phụ thuộc quá nhiều vào thư viện bên thứ ba.

Cấu trúc này chia làm 4 phần chính: DTO, Specification Builder, Repository và Service/Controller.

Ho tro paging, sorting, filter
Update readme
---------

bổ sung thêm unit test và script test py
sau đó chạy thử các test để đảm bảo API hoạt động đúng

----------

1. Cấu trúc ApiResponse hỗ trợ Lỗi
Chúng ta sẽ bổ sung thêm các trường để mô tả lỗi chi tiết hơn, đặc biệt là lỗi Validation (thường gặp khi dùng FilterRequest).


public record ApiResponse<T>(
    int status,           // HTTP Status Code (200, 400, 404, 500)
    String message,      // Thông báo ngắn gọn (Success, Validation Error...)
    T data,              // Dữ liệu trả về (nếu thành công) hoặc chi tiết lỗi (nếu thất bại)
    String errorCode,    // Mã lỗi nội bộ (Ví dụ: USER_NOT_FOUND, VAL_001)
    LocalDateTime timestamp
) {
    // Factory method cho thành công
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "Operation successful", data, null, LocalDateTime.now());
    }

    // Factory method cho lỗi
    public static <T> ApiResponse<T> error(int status, String message, String errorCode, T details) {
        return new ApiResponse<>(status, message, details, errorCode, LocalDateTime.now());
    }
}
1. Các kịch bản lỗi phổ biến
A. Lỗi không tìm thấy dữ liệu (404 Not Found)
Khi người dùng filter một ID không tồn tại hoặc danh sách rỗng (tùy thiết kế).

JSON

{
  "status": 404,
  "message": "Resource not found",
  "data": null,
  "errorCode": "PRODUCT_NOT_EXIST",
  "timestamp": "2026-01-19T10:00:00"
}
B. Lỗi Validation (400 Bad Request) - Cực kỳ quan trọng với Filter
Khi người dùng nhập minPrice > maxPrice hoặc format ngày tháng sai trong FilterRequest.

JSON

{
  "status": 400,
  "message": "Validation failed",
  "data": {
    "minPrice": "Must be less than maxPrice",
    "fromDate": "Invalid date format (yyyy-MM-dd expected)"
  },
  "errorCode": "INVALID_INPUT",
  "timestamp": "2026-01-19T10:05:00"
}

2. Cấu trúc PageResponse
public record PageResponse<T>(
    List<T> content,
    int pageNo,
    int pageSize,
    long totalElements,
    int totalPages,
    boolean last
) {
    // Constructor static để dễ dàng convert từ Page của Spring Data
    public static <T> PageResponse<T> fromPage(org.springframework.data.domain.Page<T> page) {
        return new PageResponse<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isLast()
        );
    }
}

3. Đối với PageResponse trong trường hợp lỗi
Thông thường, khi có lỗi xảy ra, chúng ta không trả về PageResponse. Thay vào đó, chúng ta trả về ApiResponse với data = null hoặc data chứa thông tin lỗi.