package com.example.todo.repository;

import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface cho Todo entity.
 * 
 * <h2>Spring Data JPA Repository:</h2>
 * <p>
 * Bằng cách extend {@link JpaRepository}, interface này tự động có các method:
 * </p>
 * <ul>
 * <li>{@code save(entity)}: Lưu entity (insert hoặc update)</li>
 * <li>{@code findById(id)}: Tìm entity theo ID</li>
 * <li>{@code findAll()}: Lấy tất cả entities</li>
 * <li>{@code deleteById(id)}: Xóa entity theo ID</li>
 * <li>{@code count()}: Đếm số lượng entities</li>
 * <li>{@code existsById(id)}: Kiểm tra entity có tồn tại không</li>
 * <li>... và nhiều method khác</li>
 * </ul>
 * 
 * <h2>JpaSpecificationExecutor:</h2>
 * <p>
 * Hỗ trợ dynamic queries với Specification pattern:
 * </p>
 * <ul>
 * <li>{@code findAll(Specification)}: Query với điều kiện động</li>
 * <li>{@code findAll(Specification, Pageable)}: Query với paging</li>
 * <li>{@code count(Specification)}: Đếm với điều kiện</li>
 * </ul>
 * 
 * <h2>Query Methods:</h2>
 * <p>
 * Spring Data JPA hỗ trợ tạo query tự động từ tên method:
 * </p>
 * <ul>
 * <li>{@code findByXxx}: Tìm theo field xxx</li>
 * <li>{@code findByXxxAndYyy}: Tìm theo nhiều fields</li>
 * <li>{@code findByXxxOrderByYyy}: Tìm và sắp xếp</li>
 * <li>{@code countByXxx}: Đếm theo điều kiện</li>
 * <li>{@code deleteByXxx}: Xóa theo điều kiện</li>
 * </ul>
 * 
 * <h2>@Repository Annotation:</h2>
 * <ul>
 * <li>Đánh dấu class là một Spring Bean thuộc tầng persistence</li>
 * <li>Tự động translate database exceptions thành Spring
 * DataAccessException</li>
 * <li>Được Spring quản lý và inject khi cần</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 * @see JpaRepository
 * @see JpaSpecificationExecutor
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long>, JpaSpecificationExecutor<Todo> {

    /**
     * Tìm tất cả todos theo trạng thái hoàn thành.
     * 
     * <p>
     * Spring Data JPA tự động tạo query:
     * </p>
     * 
     * <pre>
     * SELECT t FROM Todo t WHERE t.completed = :completed
     * </pre>
     * 
     * @param completed Trạng thái cần tìm (true/false)
     * @return Danh sách todos matching điều kiện
     */
    List<Todo> findByCompleted(Boolean completed);

    /**
     * Tìm tất cả todos theo mức độ ưu tiên.
     * 
     * @param priority Mức độ ưu tiên cần tìm
     * @return Danh sách todos matching điều kiện
     */
    List<Todo> findByPriority(Priority priority);

    /**
     * Tìm tất cả todos theo priority và trạng thái, sắp xếp theo thời gian tạo.
     * 
     * <p>
     * Spring Data JPA tự động tạo query:
     * </p>
     * 
     * <pre>
     * SELECT t FROM Todo t 
     * WHERE t.priority = :priority AND t.completed = :completed 
     * ORDER BY t.createdAt DESC
     * </pre>
     * 
     * @param priority  Mức độ ưu tiên
     * @param completed Trạng thái hoàn thành
     * @return Danh sách todos đã sắp xếp
     */
    List<Todo> findByPriorityAndCompletedOrderByCreatedAtDesc(Priority priority, Boolean completed);

    /**
     * Tìm todos có title chứa keyword (case-insensitive).
     * 
     * <p>
     * Containing = LIKE %keyword%
     * </p>
     * <p>
     * IgnoreCase = không phân biệt hoa thường
     * </p>
     * 
     * @param keyword Từ khóa cần tìm
     * @return Danh sách todos có title chứa keyword
     */
    List<Todo> findByTitleContainingIgnoreCase(String keyword);

    /**
     * Custom query sử dụng JPQL (Java Persistence Query Language).
     * 
     * <p>
     * JPQL query trên entity, không phải trên table:
     * </p>
     * <ul>
     * <li>Dùng tên Entity (Todo) thay vì tên table (todos)</li>
     * <li>Dùng tên field (title) thay vì tên column</li>
     * <li>:keyword là named parameter</li>
     * </ul>
     * 
     * @param keyword Từ khóa tìm kiếm
     * @return Danh sách todos matching
     */
    @Query("SELECT t FROM Todo t WHERE " +
            "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Todo> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Đếm số todos chưa hoàn thành.
     * 
     * @return Số lượng todos có completed = false
     */
    long countByCompletedFalse();

    /**
     * Đếm số todos theo priority.
     * 
     * @param priority Mức độ ưu tiên
     * @return Số lượng todos
     */
    long countByPriority(Priority priority);
}
