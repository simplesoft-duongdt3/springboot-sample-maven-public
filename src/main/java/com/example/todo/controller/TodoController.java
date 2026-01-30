package com.example.todo.controller;

import com.example.todo.dto.ApiResponse;
import com.example.todo.dto.PageResponse;
import com.example.todo.dto.TodoFilterRequest;
import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Priority;
import com.example.todo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller xử lý các HTTP requests cho Todo API.
 * 
 * <h2>REST API Design:</h2>
 * <table border="1">
 * <tr>
 * <th>Method</th>
 * <th>Endpoint</th>
 * <th>Mô tả</th>
 * <th>HTTP Status</th>
 * </tr>
 * <tr>
 * <td>GET</td>
 * <td>/api/todos</td>
 * <td>Lấy tất cả todos</td>
 * <td>200 OK</td>
 * </tr>
 * <tr>
 * <td>GET</td>
 * <td>/api/todos/{id}</td>
 * <td>Lấy todo theo ID</td>
 * <td>200 OK / 404 Not Found</td>
 * </tr>
 * <tr>
 * <td>POST</td>
 * <td>/api/todos</td>
 * <td>Tạo todo mới</td>
 * <td>201 Created</td>
 * </tr>
 * <tr>
 * <td>PUT</td>
 * <td>/api/todos/{id}</td>
 * <td>Cập nhật todo</td>
 * <td>200 OK / 404 Not Found</td>
 * </tr>
 * <tr>
 * <td>DELETE</td>
 * <td>/api/todos/{id}</td>
 * <td>Xóa todo</td>
 * <td>204 No Content</td>
 * </tr>
 * </table>
 * 
 * <h2>Spring REST Annotations:</h2>
 * <ul>
 * <li>{@code @RestController}: Kết hợp @Controller + @ResponseBody</li>
 * <li>{@code @RequestMapping}: Base path cho tất cả endpoints</li>
 * <li>{@code @GetMapping, @PostMapping, etc.}: Map HTTP methods</li>
 * <li>{@code @PathVariable}: Lấy value từ URL path</li>
 * <li>{@code @RequestBody}: Lấy data từ request body</li>
 * <li>{@code @RequestParam}: Lấy query parameters</li>
 * <li>{@code @Valid}: Trigger validation trên request body</li>
 * </ul>
 * 
 * <h2>OpenAPI/Swagger Annotations:</h2>
 * <ul>
 * <li>{@code @Tag}: Nhóm API trong Swagger UI</li>
 * <li>{@code @Operation}: Mô tả endpoint</li>
 * <li>{@code @ApiResponses}: Mô tả các response có thể</li>
 * <li>{@code @Parameter}: Mô tả parameter</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Todo API", description = "API quản lý danh sách công việc (Todo List)")
public class TodoController {

    private final TodoService todoService;

    // =========================================================================
    // GET - Read Operations
    // =========================================================================

    /**
     * Lấy tất cả todos.
     * 
     * @return Danh sách todos wrapped in ApiResponse
     */
    @Operation(summary = "Lấy tất cả todos", description = "Trả về danh sách tất cả các todo items trong hệ thống")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getAllTodos() {
        log.info("GET /api/todos - Fetching all todos");
        List<TodoResponse> todos = todoService.getAllTodos();
        return ResponseEntity.ok(ApiResponse.success(todos));
    }

    /**
     * Lấy todo theo ID.
     * 
     * @param id ID của todo
     * @return TodoResponse
     */
    @Operation(summary = "Lấy todo theo ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy todo", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(
            @Parameter(description = "ID của todo cần lấy") @PathVariable Long id) {
        log.info("GET /api/todos/{} - Fetching todo by id", id);
        TodoResponse todo = todoService.getTodoById(id);
        return ResponseEntity.ok(ApiResponse.success(todo));
    }

    /**
     * Lấy todos theo trạng thái hoàn thành.
     * 
     * @param completed Trạng thái (true/false)
     * @return Danh sách todos
     */
    @Operation(summary = "Lấy todos theo trạng thái hoàn thành")
    @GetMapping("/filter/completed")
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getTodosByCompleted(
            @Parameter(description = "Trạng thái hoàn thành (true/false)") @RequestParam Boolean completed) {
        log.info("GET /api/todos/filter/completed?completed={}", completed);
        List<TodoResponse> todos = todoService.getTodosByCompleted(completed);
        return ResponseEntity.ok(ApiResponse.success(todos));
    }

    /**
     * Lấy todos theo priority.
     * 
     * @param priority Mức độ ưu tiên (LOW, MEDIUM, HIGH)
     * @return Danh sách todos
     */
    @Operation(summary = "Lấy todos theo mức độ ưu tiên")
    @GetMapping("/filter/priority")
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getTodosByPriority(
            @Parameter(description = "Mức độ ưu tiên", schema = @Schema(implementation = Priority.class)) @RequestParam Priority priority) {
        log.info("GET /api/todos/filter/priority?priority={}", priority);
        List<TodoResponse> todos = todoService.getTodosByPriority(priority);
        return ResponseEntity.ok(ApiResponse.success(todos));
    }

    /**
     * Tìm kiếm todos theo keyword.
     * 
     * @param keyword Từ khóa tìm kiếm
     * @return Danh sách todos matching
     */
    @Operation(summary = "Tìm kiếm todos theo từ khóa")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TodoResponse>>> searchTodos(
            @Parameter(description = "Từ khóa tìm kiếm trong title và description") @RequestParam String keyword) {
        log.info("GET /api/todos/search?keyword={}", keyword);
        List<TodoResponse> todos = todoService.searchTodos(keyword);
        return ResponseEntity.ok(ApiResponse.success(todos));
    }

    /**
     * Filter todos với Specification pattern, hỗ trợ paging và sorting.
     * 
     * @param filter TodoFilterRequest chứa các điều kiện lọc
     * @return Page of TodoResponse
     */
    @Operation(summary = "Filter todos với paging và sorting", description = "Lọc todos theo các điều kiện: title (LIKE), priority, completed, date range. "
            +
            "Hỗ trợ paging (page, size) và sorting (sortBy, sortDirection).")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Request không hợp lệ", content = @Content)
    })
    @PostMapping("/filter")
    public ResponseEntity<ApiResponse<PageResponse<TodoResponse>>> filterTodos(@RequestBody TodoFilterRequest filter) {
        log.info("POST /api/todos/filter - Filtering todos");
        Page<TodoResponse> result = todoService.filterTodos(filter);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(result)));
    }

    // =========================================================================
    // POST - Create Operation
    // =========================================================================

    /**
     * Tạo todo mới.
     * 
     * @param request TodoRequest chứa data
     * @return Todo vừa tạo với HTTP 201 Created
     */
    @Operation(summary = "Tạo todo mới")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Tạo thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Request không hợp lệ", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(
            @Valid @RequestBody TodoRequest request) {
        log.info("POST /api/todos - Creating new todo: {}", request.getTitle());
        TodoResponse createdTodo = todoService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(createdTodo));
    }

    // =========================================================================
    // PUT - Update Operation
    // =========================================================================

    /**
     * Cập nhật todo.
     * 
     * @param id      ID của todo cần update
     * @param request Data mới
     * @return Todo đã update
     */
    @Operation(summary = "Cập nhật todo")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy todo", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Request không hợp lệ", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @Parameter(description = "ID của todo cần cập nhật") @PathVariable Long id,
            @Valid @RequestBody TodoRequest request) {
        log.info("PUT /api/todos/{} - Updating todo", id);
        TodoResponse updatedTodo = todoService.updateTodo(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedTodo, "Updated successfully"));
    }

    /**
     * Toggle trạng thái completed của todo.
     * 
     * @param id ID của todo
     * @return Todo đã update
     */
    @Operation(summary = "Toggle trạng thái hoàn thành")
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<TodoResponse>> toggleCompleted(
            @Parameter(description = "ID của todo") @PathVariable Long id) {
        log.info("PATCH /api/todos/{}/toggle - Toggling completed status", id);
        TodoResponse updatedTodo = todoService.toggleCompleted(id);
        return ResponseEntity.ok(ApiResponse.success(updatedTodo, "Toggled successfully"));
    }

    // =========================================================================
    // DELETE - Delete Operation
    // =========================================================================

    /**
     * Xóa todo.
     * 
     * @param id ID của todo cần xóa
     * @return HTTP 204 No Content
     */
    @Operation(summary = "Xóa todo")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Xóa thành công"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tìm thấy todo", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(
            @Parameter(description = "ID của todo cần xóa") @PathVariable Long id) {
        log.info("DELETE /api/todos/{} - Deleting todo", id);
        todoService.deleteTodo(id);
        return ResponseEntity.ok(ApiResponse.noContent());
    }
}
