# 🏗 Kiến Trúc Hệ Thống Chi Tiết

> Tài liệu này giải thích chi tiết các khái niệm kiến trúc trong Todo Service.

---

## 📋 Mục Lục

- [Layered Architecture](#layered-architecture)
- [Data Flow](#data-flow)
- [Caching Strategy](#caching-strategy)
- [Database Design](#database-design)
- [Exception Handling](#exception-handling)

---

## Layered Architecture

### Tổng Quan

Ứng dụng được tổ chức theo **Layered Architecture** (Kiến trúc phân lớp):

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                  TodoController                          │   │
│  │  - REST endpoints                                        │   │
│  │  - Request validation                                    │   │
│  │  - DTO ↔ Entity conversion                              │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     BUSINESS LAYER                               │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                   TodoService                            │   │
│  │  - Business logic                                        │   │
│  │  - Caching logic                                         │   │
│  │  - Transaction management                                │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                   PERSISTENCE LAYER                              │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                  TodoRepository                          │   │
│  │  - Data access                                           │   │
│  │  - Query methods                                         │   │
│  │  - JPA operations                                        │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      DATA LAYER                                  │
│  ┌───────────────────┐  ┌───────────────────────────────────┐  │
│  │      Redis        │  │           PostgreSQL               │  │
│  │     (Cache)       │  │          (Database)                │  │
│  └───────────────────┘  └───────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### Chi Tiết Từng Layer

#### 1. Presentation Layer (Controller)

**Responsibility:**
- Nhận HTTP requests
- Validate input data
- Convert DTO ↔ Entity
- Return HTTP responses

**Code Example:**
```java
@RestController
@RequestMapping("/api/todos")
public class TodoController {
    
    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody TodoRequest request) {
        // 1. Nhận request
        // 2. @Valid trigger validation
        // 3. Gọi service
        // 4. Return response
        TodoResponse created = todoService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
```

#### 2. Business Layer (Service)

**Responsibility:**
- Business logic
- Transaction management
- Cache management
- Orchestration

**Code Example:**
```java
@Service
@Transactional
public class TodoService {
    
    @Cacheable(value = "todos", key = "#id")
    public TodoResponse getTodoById(Long id) {
        // Business logic
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        return TodoResponse.fromEntity(todo);
    }
}
```

#### 3. Persistence Layer (Repository)

**Responsibility:**
- Data access
- Query execution
- ORM mapping

**Code Example:**
```java
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    // Spring Data tự động implement
    List<Todo> findByCompleted(Boolean completed);
    
    // Custom JPQL query
    @Query("SELECT t FROM Todo t WHERE LOWER(t.title) LIKE %:keyword%")
    List<Todo> searchByKeyword(@Param("keyword") String keyword);
}
```

---

## Data Flow

### Create Todo Flow

```
1. Client gửi POST /api/todos
   Body: { "title": "Learn Spring", "priority": "HIGH" }
         │
         ▼
2. TodoController nhận request
   - @Valid validate TodoRequest
   - Gọi TodoService.createTodo(request)
         │
         ▼
3. TodoService xử lý
   - Build Todo entity từ request
   - Gọi TodoRepository.save(todo)
   - Invalidate cache (allTodos)
         │
         ▼
4. TodoRepository lưu vào DB
   - JPA persist entity
   - Hibernate generate SQL
   - PostgreSQL execute INSERT
         │
         ▼
5. Response trả về
   - Entity → TodoResponse
   - HTTP 201 Created
```

### Read Todo Flow (với Caching)

```
Request: GET /api/todos/1
         │
         ▼
┌─────────────────────────────┐
│   TodoService.getTodoById   │
│   @Cacheable(key = "#id")   │
└─────────────────────────────┘
         │
         ▼
    Cache Check
    ┌─────────┐
    │ Redis   │
    │ Cache   │
    └─────────┘
    │         │
  HIT       MISS
    │         │
    ▼         ▼
Return    Query DB
cached    → Cache result
data      → Return data
```

---

## Standardized API Responses

Để đảm bảo tính nhất quán cho Frontend/Mobile client, mọi API response đều được wrap trong structure chuẩn.

### 1. General Response (`ApiResponse<T>`)

Wrapper cho tất cả REST response.

```java
public record ApiResponse<T>(
    int status,             // HTTP Status Code (e.g. 200, 400, 404)
    String message,         // Human readable message
    T data,                 // Payload data (Generic T)
    String errorCode,       // Internal error code (e.g. "TODO_NOT_FOUND")
    LocalDateTime timestamp // Time of response
) {}
```

**JSON Example (Success):**
```json
{
  "status": 200,
  "message": "Operation successful",
  "data": {
    "id": 1,
    "title": "Learn Spring Boot"
  },
  "errorCode": null,
  "timestamp": "2024-01-01T10:00:00"
}
```

### 2. Pagination Response (`PageResponse<T>`)

Wrapper chuyên dụng cho các API phân trang (filter/search).

```java
public record PageResponse<T>(
    List<T> content,
    int pageNo,
    int pageSize,
    long totalElements,
    int totalPages,
    boolean last
) {}
```

**JSON Example (Paginated List):**
```json
{
  "status": 200,
  "message": "Operation successful",
  "data": {
    "content": [ ... ],
    "pageNo": 0,
    "pageSize": 10,
    "totalElements": 50,
    "totalPages": 5,
    "last": false
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

---

## Caching Strategy

### Cache Keys

| Cache Name | Key Pattern | TTL | Mô tả |
|------------|-------------|-----|-------|
| `todos` | `todos::{id}` | 30 min | Single todo by ID |
| `todoList` | `todoList::allTodos` | 10 min | All todos list |
| `todoList` | `todoList::byCompleted:{status}` | 10 min | Filtered list |

### Cache Invalidation

```
┌─────────────────────────────────────────────────────────────┐
│                    CACHE INVALIDATION                        │
└─────────────────────────────────────────────────────────────┘

CREATE → Evict: todoList::* (list đã thay đổi)

UPDATE → Evict: todos::{id}, todoList::* 

DELETE → Evict: todos::{id}, todoList::*
```

### Code Pattern

```java
// CREATE: Evict list cache
@CacheEvict(value = "todoList", allEntries = true)
public TodoResponse createTodo(TodoRequest request) { ... }

// READ: Cache result
@Cacheable(value = "todos", key = "#id")
public TodoResponse getTodoById(Long id) { ... }

// UPDATE: Evict cả single và list
@Caching(evict = {
    @CacheEvict(value = "todos", key = "#id"),
    @CacheEvict(value = "todoList", allEntries = true)
})
public TodoResponse updateTodo(Long id, TodoRequest request) { ... }

// DELETE: Evict cả single và list
@Caching(evict = {
    @CacheEvict(value = "todos", key = "#id"),
    @CacheEvict(value = "todoList", allEntries = true)
})
public void deleteTodo(Long id) { ... }
```

---

## Database Design

### Entity Relationship Diagram

```
┌───────────────────────────────────────────┐
│                 TODOS                      │
├───────────────────────────────────────────┤
│ id          BIGSERIAL     PK              │
│ title       VARCHAR(255)  NOT NULL        │
│ description TEXT          NULLABLE        │
│ completed   BOOLEAN       DEFAULT FALSE   │
│ priority    VARCHAR(20)   DEFAULT MEDIUM  │
│ created_at  TIMESTAMP     NOT NULL        │
│ updated_at  TIMESTAMP     NOT NULL        │
├───────────────────────────────────────────┤
│ INDEXES:                                  │
│ - idx_todos_completed (completed)         │
│ - idx_todos_priority (priority)           │
│ - idx_todos_created_at (created_at)       │
└───────────────────────────────────────────┘
```

Cơ chế quản lý version database tự động:

1. **Naming Convention**: `V{Timestamp}__{Description}.sql`
   - Example: `V202401011200__create_todo_table.sql`
   - Timestamp format: `YYYYMMDDHHmm` (giúp tránh conflict khi nhiều dev cùng commit)

2. **Migration Process**:

```mermaid
graph TD
    A[Application Start] --> B{Check schema_history}
    B -->|Find new files| C[Resolve Migration List]
    
    subgraph Classpath
    D[V202401011200__init.sql]
    E[V202401151430__add_priority.sql]
    end
    
    C --> D
    C --> E
    
    E --> F{Is Applied?}
    F -->|No| G[Execute SQL]
    G --> H[Update schema_history]
    F -->|Yes| I[Validate Checksum]
    I -->|Fail| J[Throw Exception]
    I -->|Pass| K[Next Migration]
    
    H --> K
    K --> L[Application Ready]
```

3. **Baseline**:
   - `schema_history` table lưu track log các file đã chạy.
   - Tuyệt đối **KHÔNG** sửa file migration đã được apply (sẽ lỗi checksum).
   - Nếu muốn sửa DB: tạo file migration mới (V+1).


---

## Exception Handling

### Exception Flow

```
Exception occurs in Service/Repository
              │
              ▼
┌─────────────────────────────────────────────────────────────┐
│                 GlobalExceptionHandler                       │
│                 @RestControllerAdvice                        │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ RuntimeException ("Todo not found")                  │   │
│  │ → ApiResponse.error()                                │   │
│  │ → HTTP 404 Not Found                                 │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ MethodArgumentNotValidException                      │   │
│  │ → ApiResponse.badRequest()                           │   │
│  │ → HTTP 400 Bad Request + field errors map           │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
              │
              ▼
┌─────────────────────────────────────────────────────────────┐
│                    JSON Error Response                       │
│ {                                                           │
│   "status": 404,                                            │
│   "message": "Todo not found with id: 1",                  │
│   "data": null,                                             │
│   "errorCode": "TODO_NOT_FOUND",                            │
│   "timestamp": "2024-01-01T12:00:00"                        │
│ }                                                           │
└─────────────────────────────────────────────────────────────┘
```

### Error Codes

Enum `ErrorCode` định nghĩa các mã lỗi hệ thống:

| Code | Description | HTTP Status |
|------|-------------|-------------|
| `TODO_NOT_FOUND` | Không tìm thấy Todo | 404 |
| `VALIDATION_ERROR` | Lỗi validate dữ liệu | 400 |
| `INTERNAL_ERROR` | Lỗi hệ thống không mong muốn | 500 |

---

## Tổng Kết

| Pattern | Implementation | Benefit |
|---------|----------------|---------|
| Layered Architecture | Controller → Service → Repository | Separation of concerns |
| Repository Pattern | JpaRepository | Abstraction over data access |
| DTO Pattern | TodoRequest, TodoResponse | API contract stability |
| Caching | Redis + @Cacheable | Performance optimization |
| DB Migration | Flyway | Version control for schema |
| Global Exception Handler | @RestControllerAdvice | Consistent error responses |
