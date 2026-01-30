# 📝 Todo Service - Spring Boot 3 REST API

> **Template project cho Fresher Training** - Học cách xây dựng REST API với Spring Boot 3, PostgreSQL, Liquibase, Redis, và Docker.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.9-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/projects/jdk/21/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)](https://docs.docker.com/compose/)
[![Tests](https://img.shields.io/badge/Tests-50%2B%20Passed-success.svg)]()

---

## 📋 Mục Lục

- [Giới Thiệu](#-giới-thiệu)
- [Kiến Trúc Hệ Thống](#-kiến-trúc-hệ-thống)
- [Tech Stack](#-tech-stack)
- [Cấu Trúc Project](#-cấu-trúc-project)
- [Cài Đặt & Chạy](#-cài-đặt--chạy)
- [API Documentation](#-api-documentation)
- [Unit Testing](#-unit-testing)
- [Database Migration](#-database-migration)
- [Redis Caching](#-redis-caching)
- [Best Practices](#-best-practices)

---

## 🎯 Giới Thiệu

Todo Service là một ứng dụng mẫu giúp fresher học các khái niệm cơ bản trong phát triển backend với Spring Boot:

### Học được gì?

| Chủ đề | Mô tả |
|--------|-------|
| **REST API** | Thiết kế và implement CRUD API theo chuẩn REST |
| **Layered Architecture** | Tổ chức code theo layers: Controller → Service → Repository |
| **Database Migration** | Quản lý schema database với Liquibase |
| **ORM** | Sử dụng JPA/Hibernate để tương tác với database |
| **Caching** | Tối ưu performance với Redis cache |
| **Unit Testing** | Test với JUnit 5, Mockito và JaCoCo coverage |
| **Docker** | Containerize application và setup local environment |
| **API Documentation** | Tự động generate Swagger UI từ code |

---

## 🏗 Kiến Trúc Hệ Thống

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT                                   │
│                    (Browser, Mobile, etc.)                       │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SPRING BOOT APP                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐ │
│  │ Controller  │──│   Service   │──│      Repository         │ │
│  │   Layer     │  │   Layer     │  │        Layer            │ │
│  │ (REST API)  │  │ (Business)  │  │     (Data Access)       │ │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘ │
│         │               │                    │                   │
│         ▼               ▼                    ▼                   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    Swagger UI                             │   │
│  │              (API Documentation)                          │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
         │                                    │
         ▼                                    ▼
┌─────────────────┐                ┌─────────────────────────────┐
│      REDIS      │                │        POSTGRESQL           │
│    (Cache)      │                │        (Database)           │
│                 │                │                             │
│  - Fast read    │                │  - Liquibase migrations     │
│  - TTL support  │                │  - JPA/Hibernate            │
└─────────────────┘                └─────────────────────────────┘
```

### Layered Architecture Flow

```
HTTP Request → Controller → Service → Repository → Database
                    │           │
                    │           ▼
                    │        Cache (Redis)
                    │           │
HTTP Response ←── DTO ←── Entity
```

---

## 🛠 Tech Stack

### Core Framework

| Thư viện | Version | Mô tả |
|----------|---------|-------|
| **Spring Boot** | 3.5.9 | Framework chính, auto-configuration |
| **Spring Web** | - | Xây dựng REST API với embedded Tomcat |
| **Spring Data JPA** | - | ORM framework, repository pattern |
| **Spring Validation** | - | Validate request data |
| **Spring Actuator** | - | Health checks, monitoring |

### Database & Migration

| Thư viện | Version | Mô tả |
|----------|---------|-------|
| **PostgreSQL** | 15 | Relational database |
| **Liquibase** | 4.3.0 | Database migration tool |
| **HikariCP** | - | Connection pooling (mặc định của Spring) |

### Caching

| Thư viện | Version | Mô tả |
|----------|---------|-------|
| **Spring Data Redis** | - | Redis integration |
| **Redis** | 7 | In-memory cache |

### Development Tools

| Thư viện | Mô tả |
|----------|-------|
| **Lombok** | Reduce boilerplate (getters, setters, builders) |
| **DevTools** | Auto-restart khi code thay đổi |
| **SpringDoc OpenAPI** | Generate Swagger UI từ code |

### Testing

| Thư viện | Mô tả |
|----------|-------|
| **JUnit 5** | Testing framework |
| **Mockito** | Mocking framework |
| **Spring MockMvc** | Test REST controllers |
| **JaCoCo** | Code coverage reporting |

### Infrastructure

| Tool | Mô tả |
|------|-------|
| **Docker** | Containerization |
| **Docker Compose** | Multi-container orchestration |

---

## 📁 Cấu Trúc Project

```
springboot-sample-maven/
├── src/
│   └── main/
│       ├── java/com/example/todo/
│       │   ├── TodoApplication.java      # Main application
│       │   ├── config/
│       │   │   ├── OpenApiConfig.java    # Swagger configuration
│       │   │   └── RedisConfig.java      # Redis cache configuration
│       │   ├── controller/
│       │   │   └── TodoController.java   # REST endpoints
│       │   ├── dto/
│       │   │   ├── TodoRequest.java      # Request body DTO
│       │   │   └── TodoResponse.java     # Response body DTO
│       │   ├── entity/
│       │   │   ├── Todo.java             # JPA entity
│       │   │   └── Priority.java         # Enum for priority
│       │   ├── exception/
│       │   │   └── GlobalExceptionHandler.java  # Error handling
│       │   ├── repository/
│       │   │   └── TodoRepository.java   # Data access layer
│       │   └── service/
│       │       └── TodoService.java      # Business logic + caching
│       └── resources/
│           ├── application.yml           # Application config
│           └── db/changelog/
│               ├── db.changelog-master.xml   # Master change log
│               ├── features/                 # Feature-based change logs
│               └── sql/                      # SQL Scripts
│                   ├── todo/
│                   └── auth/
├── docs/
│   └── ARCHITECTURE.md                   # Chi tiết kiến trúc
├── src/test/java/                         # Unit tests
│   └── com/example/todo/
│       ├── TodoApplicationTests.java
│       ├── controller/TodoControllerTest.java
│       ├── service/TodoServiceTest.java
│       ├── dto/
│       └── entity/
├── Dockerfile                            # Multi-stage build
├── docker-compose.yml                    # Local environment
├── .dockerignore
├── .gitignore
├── pom.xml                               # Maven dependencies
└── README.md                             # Documentation (file này)
```

---

## 🚀 Cài Đặt & Chạy

### Yêu Cầu

- **Docker** & **Docker Compose** (recommended)
- Hoặc:
  - Java 21+
  - Maven 3.8+
  - PostgreSQL 15
  - Redis 7
  - Config sẵn file `.env` (tạo từ `.env.example` hoặc tự define)

### Chạy với Docker (Recommended)

```bash
# Clone repository
git clone <repo-url>
cd springboot-sample-maven

# Start tất cả services
docker-compose up -d

# Xem logs
docker-compose logs -f app

# Kiểm tra services
docker-compose ps
```

**Access:**
- 🌐 API: http://localhost:8080/api/todos
- 📖 Swagger UI: http://localhost:8080/swagger-ui.html
- ❤️ Health Check: http://localhost:8080/actuator/health

### Chạy Local (Development)

```bash
# 1. Start PostgreSQL & Redis (Docker)
docker-compose up -d postgres redis

# 2. Build project
./mvnw clean compile

# 3. Run application
./mvnw spring-boot:run

# Hoặc run trong IDE
# Run TodoApplication.java
```

### Stop & Cleanup

```bash
# Stop services
docker-compose down

# Stop và xóa volumes (database data)
docker-compose down -v
```

### 🧪 API Testing Script

Python script để test tất cả API endpoints:

```bash
# Cài đặt (lần đầu)
cd scripts
python3 -m venv venv
source venv/bin/activate
pip install requests

# Chạy tests
python test_api.py
```

**Kết quả được lưu vào:** `scripts/logs/test_results_YYYYMMDD_HHMMSS.log`

| Test | Mô tả |
|------|-------|
| Health Check | Kiểm tra `/actuator/health` |
| Swagger UI | Kiểm tra Swagger UI accessible |
| CRUD Operations | GET, POST, PUT, PATCH, DELETE |
| Filtering | Filter by completed, priority |
| Search | Search by keyword |
| Error Handling | 404 for non-existent, 400 for invalid |

---

## 📚 API Documentation

### Standardized API Response

Tất cả API endpoints (ngoại trừ actuators/swagger) trả về response theo format chuẩn:

```json
{
  "status": 200,
  "message": "Operation successful",
  "data": { ... },          // Actual payload (Object or List)
  "errorCode": null,        // Non-null if error
  "timestamp": "2024-01-01T12:00:00"
}
```

### Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| `GET` | `/api/todos` | Lấy tất cả todos |
| `GET` | `/api/todos/{id}` | Lấy todo theo ID |
| `POST` | `/api/todos` | Tạo todo mới |
| `PUT` | `/api/todos/{id}` | Cập nhật todo |
| `PATCH` | `/api/todos/{id}/toggle` | Toggle completed status |
| `DELETE` | `/api/todos/{id}` | Xóa todo |
| `POST` | `/api/todos/filter` | **Filter với paging/sorting** |
| `GET` | `/api/todos/filter/completed?completed=` | Filter by status |
| `GET` | `/api/todos/filter/priority?priority=` | Filter by priority |
| `GET` | `/api/todos/search?keyword=` | Search by keyword |

### Filter API (Specification Pattern)

Lọc todos với hỗ trợ paging và sorting:

```bash
curl -X POST http://localhost:8080/api/todos/filter \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Spring",
    "priority": "HIGH",
    "completed": false,
    "page": 0,
    "size": 10,
    "sortBy": "createdAt",
    "sortDirection": "DESC"
  }'
```

**Response (Standardized Page format):**
```json
{
  "status": 200,
  "message": "Operation successful",
  "data": {
    "content": [...],
    "totalElements": 5,
    "totalPages": 1,
    "pageSize": 10,
    "pageNo": 0,
    "last": false
  },
  "timestamp": "..."
}
```

### Ví Dụ Request

**Tạo Todo mới:**
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Học Spring Boot",
    "description": "Hoàn thành tutorial",
    "priority": "HIGH"
  }'
```

**Response:**
```json
{
  "status": 201,
  "message": "Resource created successfully",
  "data": {
    "id": 1,
    "title": "Học Spring Boot",
    "description": "Hoàn thành tutorial",
    "completed": false,
    "priority": "HIGH",
    "createdAt": "2024-01-01T12:00:00",
    "updatedAt": "2024-01-01T12:00:00"
  },
  "timestamp": "..."
}
```

**Lấy tất cả Todos:**
```bash
curl http://localhost:8080/api/todos
```

**Update Todo:**
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Updated title", "completed": true}'
```

**Delete Todo:**
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

### Swagger UI

Truy cập **http://localhost:8080/swagger-ui.html** để xem interactive API documentation.

---

## 🧪 Unit Testing

### Test Structure

| Test Class | Tests | Mô tả |
|------------|-------|-------|
| `TodoServiceTest` | 18 | Service layer tests với Mockito |
| `TodoControllerTest` | 16 | Controller tests với MockMvc |
| `TodoResponseTest` | 3 | DTO conversion tests |
| `TodoRequestTest` | 5 | Validation tests |
| `TodoTest` | 4 | Entity tests |
| `PriorityTest` | 4 | Enum tests |
| **Total** | **50+** | **ALL PASSED** ✅ |

### Chạy Tests

```bash
# Chạy tất cả tests
mvn clean test

# Chạy tests với coverage report
mvn clean test jacoco:report

# Xem coverage report
open target/site/jacoco/index.html
```

### Test Patterns

**Service Test (Mockito):**
```java
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    @Mock
    private TodoRepository todoRepository;
    
    @InjectMocks
    private TodoService todoService;
    
    @Test
    void shouldReturnTodoWhenExists() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));
        TodoResponse result = todoService.getTodoById(1L);
        assertThat(result.getId()).isEqualTo(1L);
    }
}
```

**Controller Test (MockMvc):**
```java
@WebMvcTest(TodoController.class)
class TodoControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TodoService todoService;
    
    @Test
    void shouldReturnAllTodos() throws Exception {
        mockMvc.perform(get("/api/todos"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$", hasSize(2)));
    }
}
```

---

## 🗄 Database Migration (Liquibase)

### Tại sao dùng Liquibase?
Trong project này, chúng ta sử dụng chiến lược **Hybrid** (XML + SQL) của Liquibase:
- **XML**: Dùng để quản lý luồng (`include`), thứ tự chạy (`changeSet`), và điều kiện (`preConditions`, `rollback`).
- **SQL**: Dùng để viết script tạo bảng, insert data một cách linh hoạt, dễ review.

### Cấu trúc thư mục
```text
src/main/resources/db/changelog/
├── db.changelog-master.xml           <-- File tổng (Master)
├── features/                         <-- Chứa các file config con theo tính năng
│   ├── todo-service.xml
│   └── auth-service.xml
└── sql/                              <-- Chứa các file SQL thuần túy
    ├── todo/
    │   ├── 20260119_0900-create-todo.sql
    │   └── 20260130_1030-add-assignee-to-todo.sql
    └── auth/
        └── 20260130_1000-create-users.sql
```

### Naming Convention
1. **ChangeSet ID**: `[feature]-[sequence]-[action]` (ví dụ: `todo-001-create-table`)
2. **SQL Filename**: `YYYYMMDD_HHmm-[action].sql` (ví dụ: `20260130_1000-create-users.sql`)

### Quy tắc làm việc
1. **Luôn dùng TIMESTAMP** trong tên file SQL để tránh conflict.
2. **Không sửa** các file SQL cũ đã chạy. Cần sửa DB -> Tạo file mới + ChangeSet mới.
3. **Rollback**: Định nghĩa rollback logic rõ ràng trong thẻ `<rollback>` (có thể viết SQL hoặc trỏ tới file SQL đảo ngược).

---

## ⚡ Redis Caching

### Caching Strategy

```
┌─────────────────────────────────────────────────────────────┐
│                     GET /api/todos/1                        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  Check Redis    │
                    │    Cache        │
                    └─────────────────┘
                         │       │
                    Cache Hit  Cache Miss
                         │       │
                         ▼       ▼
                    ┌───────┐ ┌──────────────┐
                    │Return │ │ Query DB     │
                    │Cached │ │ Cache Result │
                    │Data   │ │ Return Data  │
                    └───────┘ └──────────────┘
```

### Cache Annotations

| Annotation | Mô tả | Khi dùng |
|------------|-------|----------|
| `@Cacheable` | Cache kết quả method | Read operations |
| `@CacheEvict` | Xóa cache | Update/Delete |
| `@CachePut` | Update cache | After update |

### Ví Dụ Code

```java
// Cache kết quả - subsequent calls sẽ trả về từ cache
@Cacheable(value = "todos", key = "#id")
public TodoResponse getTodoById(Long id) {
    return todoRepository.findById(id);
}

// Xóa cache khi data thay đổi
@CacheEvict(value = "todos", key = "#id")
public void deleteTodo(Long id) {
    todoRepository.deleteById(id);
}
```

### Verify Caching

1. Gọi GET API lần đầu → Check logs, thấy "Fetching from database"
2. Gọi GET API lần 2 → Không thấy log → Data từ cache

---

## ✅ Best Practices

### 1. Layered Architecture
```
Controller (HTTP) → Service (Business) → Repository (Data)
```
- Mỗi layer có responsibility riêng
- Dễ test, maintain, và scale

### 2. DTO Pattern
- **Entity**: Ánh xạ database table
- **Request DTO**: Nhận data từ client
- **Response DTO**: Trả data cho client
- Không expose Entity trực tiếp ra API

### 3. Exception Handling
- Global exception handler (`@RestControllerAdvice`)
- Consistent error response format
- Hide internal errors

### 4. Validation
- Validate input tại Controller level
- Dùng Bean Validation annotations

### 5. Database
- Liquibase quản lý schema changes
- JPA cho ORM, không viết raw SQL
- Index cho frequently queried columns

### 6. Caching
- Cache read-heavy operations
- Invalidate cache khi data thay đổi
- Set appropriate TTL

### 7. Docker
- Multi-stage build để giảm image size
- Health checks cho containers
- Non-root user trong container

---

## 📖 Tài Liệu Thêm

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Liquibase Documentation](https://docs.liquibase.com/)
- [Redis Caching](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)
- [Docker Documentation](https://docs.docker.com/)

---

## 👥 Contributing

1. Fork repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

---

## 📄 License

MIT License - Xem [LICENSE](LICENSE) file.

---

**Made with ❤️ for Fresher Training**
