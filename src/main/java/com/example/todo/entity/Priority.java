package com.example.todo.entity;

/**
 * Enum định nghĩa các mức độ ưu tiên của Todo.
 * 
 * <h2>Các giá trị:</h2>
 * <ul>
 * <li>{@code LOW}: Ưu tiên thấp - công việc không gấp</li>
 * <li>{@code MEDIUM}: Ưu tiên trung bình - công việc bình thường</li>
 * <li>{@code HIGH}: Ưu tiên cao - công việc quan trọng, cần làm ngay</li>
 * </ul>
 * 
 * <h2>Tại sao dùng Enum?</h2>
 * <ul>
 * <li>Type-safe: Compiler sẽ báo lỗi nếu dùng sai giá trị</li>
 * <li>Dễ maintain: Thêm/sửa giá trị tập trung một chỗ</li>
 * <li>IDE support: Auto-complete khi code</li>
 * <li>Serialization: Tự động convert sang/từ String khi lưu DB</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
public enum Priority {

    /**
     * Ưu tiên thấp - Công việc không gấp, có thể làm sau.
     */
    LOW,

    /**
     * Ưu tiên trung bình - Công việc bình thường.
     */
    MEDIUM,

    /**
     * Ưu tiên cao - Công việc quan trọng, cần hoàn thành sớm.
     */
    HIGH
}
