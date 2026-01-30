package com.example.todo.specification;

import com.example.todo.dto.TodoFilterRequest;
import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Specification Builder cho Todo entity.
 * 
 * <h2>JPA Criteria API:</h2>
 * Specification pattern cho phép xây dựng dynamic queries một cách type-safe.
 * 
 * <h2>Supported Filters:</h2>
 * <ul>
 * <li>title: LIKE search (case-insensitive)</li>
 * <li>priority: Exact match</li>
 * <li>completed: Exact match</li>
 * <li>fromDate: createdAt >= fromDate</li>
 * <li>toDate: createdAt <= toDate</li>
 * </ul>
 * 
 * <h2>Usage:</h2>
 * 
 * <pre>
 * Specification&lt;Todo&gt; spec = TodoSpecification.build(filterRequest);
 * Page&lt;Todo&gt; result = todoRepository.findAll(spec, pageable);
 * </pre>
 * 
 * @author Example Team
 * @version 1.0.0
 */
public class TodoSpecification {

    private TodoSpecification() {
        // Utility class - prevent instantiation
    }

    /**
     * Build Specification từ filter request.
     * 
     * @param filter TodoFilterRequest chứa các điều kiện lọc
     * @return Specification để query
     */
    public static Specification<Todo> build(TodoFilterRequest filter) {
        return (Root<Todo> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Title: LIKE search (case-insensitive)
            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("title")),
                                "%" + filter.getTitle().toLowerCase() + "%"));
            }

            // Priority: Exact match
            if (filter.getPriority() != null) {
                predicates.add(
                        cb.equal(root.get("priority"), filter.getPriority()));
            }

            // Completed: Exact match
            if (filter.getCompleted() != null) {
                predicates.add(
                        cb.equal(root.get("completed"), filter.getCompleted()));
            }

            // From Date: createdAt >= fromDate
            if (filter.getFromDate() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(root.get("createdAt"), filter.getFromDate()));
            }

            // To Date: createdAt <= toDate
            if (filter.getToDate() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(root.get("createdAt"), filter.getToDate()));
            }

            // Combine all predicates with AND
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // ============== INDIVIDUAL SPECIFICATIONS ==============
    // Có thể dùng riêng lẻ hoặc combine với Specification.and(), Specification.or()

    /**
     * Filter by title (LIKE, case-insensitive).
     */
    public static Specification<Todo> hasTitle(String title) {
        return (root, query, cb) -> {
            if (title == null || title.isBlank()) {
                return cb.conjunction(); // No filter
            }
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }

    /**
     * Filter by priority (exact match).
     */
    public static Specification<Todo> hasPriority(Priority priority) {
        return (root, query, cb) -> {
            if (priority == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("priority"), priority);
        };
    }

    /**
     * Filter by completed status (exact match).
     */
    public static Specification<Todo> isCompleted(Boolean completed) {
        return (root, query, cb) -> {
            if (completed == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("completed"), completed);
        };
    }

    /**
     * Filter by createdAt >= fromDate.
     */
    public static Specification<Todo> createdAfter(LocalDateTime fromDate) {
        return (root, query, cb) -> {
            if (fromDate == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
        };
    }

    /**
     * Filter by createdAt <= toDate.
     */
    public static Specification<Todo> createdBefore(LocalDateTime toDate) {
        return (root, query, cb) -> {
            if (toDate == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get("createdAt"), toDate);
        };
    }
}
