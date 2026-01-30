package com.example.todo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entity class đại diện cho một Todo item trong database.
 * 
 * <h2>JPA Annotations:</h2>
 * <ul>
 * <li>{@code @Entity}: Đánh dấu class là một JPA entity, map với table trong
 * DB</li>
 * <li>{@code @Table}: Chỉ định tên table trong database</li>
 * <li>{@code @Id}: Đánh dấu field là primary key</li>
 * <li>{@code @GeneratedValue}: Cấu hình cách generate ID (IDENTITY =
 * auto-increment)</li>
 * <li>{@code @Column}: Cấu hình column properties (name, nullable,
 * length...)</li>
 * <li>{@code @Enumerated}: Cách lưu Enum vào DB (STRING = lưu tên, ORDINAL =
 * lưu số thứ tự)</li>
 * </ul>
 * 
 * <h2>Lombok Annotations:</h2>
 * <ul>
 * <li>{@code @Data}: Generate getters, setters, toString, equals, hashCode</li>
 * <li>{@code @NoArgsConstructor}: Generate constructor không tham số (JPA yêu
 * cầu)</li>
 * <li>{@code @AllArgsConstructor}: Generate constructor với tất cả tham số</li>
 * <li>{@code @Builder}: Implement Builder pattern để tạo object</li>
 * </ul>
 * 
 * <h2>Hibernate Annotations:</h2>
 * <ul>
 * <li>{@code @CreationTimestamp}: Tự động set thời gian khi entity được
 * tạo</li>
 * <li>{@code @UpdateTimestamp}: Tự động update thời gian khi entity được
 * sửa</li>
 * </ul>
 * 
 * <h2>Serializable:</h2>
 * Entity implement Serializable để hỗ trợ:
 * <ul>
 * <li>Redis caching: Object cần serialize để lưu vào Redis</li>
 * <li>Session storage: Lưu object trong HTTP session</li>
 * <li>RMI: Remote Method Invocation</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Entity
@Table(name = "todos", indexes = {
        @Index(name = "idx_todos_completed", columnList = "completed"),
        @Index(name = "idx_todos_priority", columnList = "priority"),
        @Index(name = "idx_todos_created_at", columnList = "created_at"),
        @Index(name = "idx_todos_assignee", columnList = "assignee_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Todo implements Serializable {

    /**
     * Serial version UID cho serialization.
     * Cần thiết khi lưu object vào Redis cache.
     */
    private static final long serialVersionUID = 1L;

    /**
     * ID duy nhất của todo (auto-generated).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tiêu đề của todo.
     * Bắt buộc, tối đa 255 ký tự.
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * Mô tả chi tiết của todo.
     * Có thể null, không giới hạn độ dài (TEXT type).
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Trạng thái hoàn thành.
     * true = đã hoàn thành, false = chưa hoàn thành.
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;

    /**
     * Mức độ ưu tiên của todo.
     * Lưu dưới dạng STRING trong database (LOW, MEDIUM, HIGH).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    /**
     * Người được giao todo.
     * Many-to-One relationship.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    /**
     * Thời điểm tạo todo.
     * Tự động set khi entity được persist lần đầu.
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời điểm cập nhật gần nhất.
     * Tự động update mỗi khi entity được modify.
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
