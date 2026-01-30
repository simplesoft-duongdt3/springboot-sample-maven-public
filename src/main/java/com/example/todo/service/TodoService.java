package com.example.todo.service;

import com.example.todo.dto.TodoFilterRequest;
import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import com.example.todo.specification.TodoSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer xử lý business logic cho Todo.
 * 
 * <h2>Service Layer trong Layered Architecture:</h2>
 * 
 * <pre>
 * Controller → Service → Repository → Database
 *     ↓           ↓           ↓
 *   HTTP      Business    Data Access
 *   Logic      Logic       Logic
 * </pre>
 * 
 * <h2>Redis Caching Annotations:</h2>
 * <ul>
 * <li>{@code @Cacheable}: Cache kết quả. Lần gọi đầu → query DB, lần sau → lấy
 * từ cache</li>
 * <li>{@code @CacheEvict}: Xóa cache. Dùng khi data thay đổi (update,
 * delete)</li>
 * <li>{@code @CachePut}: Update cache. Luôn execute method và update cache</li>
 * <li>{@code @Caching}: Combine nhiều cache annotations</li>
 * </ul>
 * 
 * <h2>Cache Key:</h2>
 * <ul>
 * <li>{@code key = "#id"}: Dùng parameter id làm cache key</li>
 * <li>{@code key = "#result.id"}: Dùng field của result làm key</li>
 * <li>{@code key = "'allTodos'"}: Dùng literal string làm key</li>
 * </ul>
 * 
 * <h2>@Transactional:</h2>
 * <ul>
 * <li>Class-level: Tất cả public methods đều transactional</li>
 * <li>{@code readOnly = true}: Optimize cho read operations</li>
 * <li>Rollback tự động khi có RuntimeException</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TodoService {

    /**
     * Cache name constants.
     */
    private static final String CACHE_TODO = "todos";
    private static final String CACHE_TODO_LIST = "todoList";

    /**
     * Repository được inject qua constructor (Lombok @RequiredArgsConstructor).
     */
    private final TodoRepository todoRepository;

    // =========================================================================
    // READ OPERATIONS (có Caching)
    // =========================================================================

    /**
     * Lấy tất cả todos.
     * 
     * <p>
     * {@code @Cacheable}: Cache toàn bộ list với key "allTodos".
     * Khi cache hit, method không execute, trả về từ cache ngay.
     * </p>
     * 
     * @return Danh sách tất cả todos
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CACHE_TODO_LIST, key = "'allTodos'")
    public List<TodoResponse> getAllTodos() {
        log.info("Fetching all todos from database");
        return todoRepository.findAll().stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo theo ID.
     * 
     * <p>
     * {@code @Cacheable}: Cache từng todo theo ID.
     * Ví dụ: todo với id=1 sẽ có cache key "todos::1".
     * </p>
     * 
     * @param id ID của todo
     * @return TodoResponse
     * @throws RuntimeException nếu không tìm thấy todo
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CACHE_TODO, key = "#id")
    public TodoResponse getTodoById(Long id) {
        log.info("Fetching todo with id: {} from database", id);
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));
        return TodoResponse.fromEntity(todo);
    }

    /**
     * Tìm todos theo trạng thái hoàn thành.
     * 
     * @param completed Trạng thái cần tìm
     * @return Danh sách todos
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CACHE_TODO_LIST, key = "'byCompleted:' + #completed")
    public List<TodoResponse> getTodosByCompleted(Boolean completed) {
        log.info("Fetching todos with completed={} from database", completed);
        return todoRepository.findByCompleted(completed).stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Tìm todos theo priority.
     * 
     * @param priority Mức độ ưu tiên
     * @return Danh sách todos
     */
    @Transactional(readOnly = true)
    @Cacheable(value = CACHE_TODO_LIST, key = "'byPriority:' + #priority")
    public List<TodoResponse> getTodosByPriority(Priority priority) {
        log.info("Fetching todos with priority={} from database", priority);
        return todoRepository.findByPriority(priority).stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Tìm kiếm todos theo keyword.
     * 
     * @param keyword Từ khóa tìm kiếm
     * @return Danh sách todos matching
     */
    @Transactional(readOnly = true)
    public List<TodoResponse> searchTodos(String keyword) {
        log.info("Searching todos with keyword: {}", keyword);
        return todoRepository.searchByKeyword(keyword).stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Filter todos với Specification pattern, hỗ trợ paging và sorting.
     * 
     * <h2>Filter Flow:</h2>
     * 
     * <pre>
     * Request → Normalize → Build Specification → Query with Pageable → Map to Response
     * </pre>
     * 
     * @param filter TodoFilterRequest chứa các điều kiện lọc
     * @return Page of TodoResponse
     */
    @Transactional(readOnly = true)
    public Page<TodoResponse> filterTodos(TodoFilterRequest filter) {
        // Normalize filter values
        filter.normalize();

        log.info(
                "Filtering todos with: title={}, priority={}, completed={}, page={}, size={}, sortBy={}, sortDirection={}",
                filter.getTitle(), filter.getPriority(), filter.getCompleted(),
                filter.getPage(), filter.getSize(), filter.getSortBy(), filter.getSortDirection());

        // Build Pageable with sorting
        Sort sort = Sort.by(
                Sort.Direction.fromString(filter.getSortDirection()),
                filter.getSortBy());
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        // Build Specification and query
        Specification<Todo> spec = TodoSpecification.build(filter);
        Page<Todo> todoPage = todoRepository.findAll(spec, pageable);

        log.info("Found {} todos (page {} of {})",
                todoPage.getTotalElements(),
                todoPage.getNumber() + 1,
                todoPage.getTotalPages());

        // Map to response
        return todoPage.map(TodoResponse::fromEntity);
    }

    // =========================================================================
    // WRITE OPERATIONS (evict cache)
    // =========================================================================

    /**
     * Tạo todo mới.
     * 
     * <p>
     * {@code @CacheEvict}: Xóa cache list vì list đã thay đổi.
     * {@code @CachePut}: Cache todo mới với ID.
     * </p>
     * 
     * @param request TodoRequest chứa data
     * @return Todo vừa tạo
     */
    @Caching(evict = {
            @CacheEvict(value = CACHE_TODO_LIST, allEntries = true)
    })
    public TodoResponse createTodo(TodoRequest request) {
        log.info("Creating new todo: {}", request.getTitle());

        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .completed(request.getCompleted() != null ? request.getCompleted() : false)
                .build();

        Todo savedTodo = todoRepository.save(todo);
        log.info("Created todo with id: {}", savedTodo.getId());

        return TodoResponse.fromEntity(savedTodo);
    }

    /**
     * Cập nhật todo.
     * 
     * <p>
     * {@code @CacheEvict}: Xóa cache cũ của todo và list.
     * {@code @CachePut}: Update cache với data mới.
     * </p>
     * 
     * @param id      ID của todo cần update
     * @param request Data mới
     * @return Todo đã update
     */
    @Caching(evict = {
            @CacheEvict(value = CACHE_TODO_LIST, allEntries = true),
            @CacheEvict(value = CACHE_TODO, key = "#id")
    })
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        log.info("Updating todo with id: {}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        // Chỉ update các fields được truyền (partial update)
        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }

        Todo updatedTodo = todoRepository.save(todo);
        log.info("Updated todo with id: {}", id);

        return TodoResponse.fromEntity(updatedTodo);
    }

    /**
     * Xóa todo.
     * 
     * <p>
     * {@code @CacheEvict}: Xóa todo khỏi cache và invalidate list cache.
     * </p>
     * 
     * @param id ID của todo cần xóa
     */
    @Caching(evict = {
            @CacheEvict(value = CACHE_TODO, key = "#id"),
            @CacheEvict(value = CACHE_TODO_LIST, allEntries = true)
    })
    public void deleteTodo(Long id) {
        log.info("Deleting todo with id: {}", id);

        if (!todoRepository.existsById(id)) {
            throw new RuntimeException("Todo not found with id: " + id);
        }

        todoRepository.deleteById(id);
        log.info("Deleted todo with id: {}", id);
    }

    /**
     * Toggle trạng thái completed của todo.
     * 
     * @param id ID của todo
     * @return Todo đã update
     */
    @Caching(evict = {
            @CacheEvict(value = CACHE_TODO_LIST, allEntries = true),
            @CacheEvict(value = CACHE_TODO, key = "#id")
    })
    public TodoResponse toggleCompleted(Long id) {
        log.info("Toggling completed status for todo id: {}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        todo.setCompleted(!todo.getCompleted());
        Todo updatedTodo = todoRepository.save(todo);

        log.info("Toggled todo {} completed status to: {}", id, updatedTodo.getCompleted());
        return TodoResponse.fromEntity(updatedTodo);
    }
}
