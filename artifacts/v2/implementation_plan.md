# Filter API với Specification Pattern

## Mục tiêu

Triển khai API filter sử dụng **Manual DTO + Specification** pattern với hỗ trợ:
- ✅ Dynamic filtering (title, priority, completed, date range)
- ✅ Paging (page, size)
- ✅ Sorting (sortBy, sortDirection)

---

## Proposed Changes

### 1. Filter DTO

#### [NEW] [TodoFilterRequest.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/dto/TodoFilterRequest.java)

```java
public class TodoFilterRequest {
    private String title;           // LIKE search
    private Priority priority;       // Exact match
    private Boolean completed;       // Exact match
    private LocalDateTime fromDate;  // >= createdAt
    private LocalDateTime toDate;    // <= createdAt
    
    // Paging
    private Integer page = 0;
    private Integer size = 10;
    
    // Sorting
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
}
```

---

### 2. Specification Builder

#### [NEW] [TodoSpecification.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/specification/TodoSpecification.java)

Build dynamic queries using JPA Criteria API:

```java
public class TodoSpecification {
    public static Specification<Todo> build(TodoFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (filter.getTitle() != null) {
                predicates.add(cb.like(cb.lower(root.get("title")), 
                    "%" + filter.getTitle().toLowerCase() + "%"));
            }
            // ... more predicates
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
```

---

### 3. Repository

#### [MODIFY] [TodoRepository.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/repository/TodoRepository.java)

Extend `JpaSpecificationExecutor<Todo>` to support Specification queries.

---

### 4. Service & Controller

#### [MODIFY] [TodoService.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/service/TodoService.java)

```java
public Page<TodoResponse> filterTodos(TodoFilterRequest filter) {
    Pageable pageable = PageRequest.of(
        filter.getPage(), filter.getSize(), 
        Sort.by(Sort.Direction.fromString(filter.getSortDirection()), 
                filter.getSortBy())
    );
    return todoRepository.findAll(TodoSpecification.build(filter), pageable)
                         .map(TodoResponse::fromEntity);
}
```

#### [MODIFY] [TodoController.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/controller/TodoController.java)

```java
@PostMapping("/filter")
public Page<TodoResponse> filterTodos(@RequestBody TodoFilterRequest filter)
```

---

## API Usage

```bash
POST /api/todos/filter
Content-Type: application/json

{
    "title": "Spring",
    "priority": "HIGH",
    "completed": false,
    "page": 0,
    "size": 10,
    "sortBy": "createdAt",
    "sortDirection": "DESC"
}
```

---

## Verification Plan

1. Run unit tests: `mvn clean test`
2. Test API with filter script: `python scripts/test_api.py`
3. Manual testing via Swagger UI
