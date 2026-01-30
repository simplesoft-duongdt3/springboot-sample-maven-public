# Spring Boot 3 Todo Service - Implementation Plan

Xây dựng một ứng dụng Spring Boot 3 quản lý Todo List với đầy đủ CRUD API, sử dụng PostgreSQL làm database, Flyway cho database migration, Redis cho caching, và Docker/Docker Compose để containerization. Project phục vụ mục đích training cho fresher.

## User Review Required

> [!IMPORTANT]
> **Phạm vi dự án**: Đây là một template project đơn giản để hướng dẫn fresher. Tập trung vào việc minh họa các concept cơ bản thay vì xây dựng production-ready application.

> [!NOTE]
> **Ngôn ngữ documentation**: README và comments trong code sẽ viết bằng tiếng Việt để phù hợp với đối tượng học viên.

---

## Proposed Changes

### 1. Project Structure & Configuration

#### [NEW] [pom.xml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/pom.xml)
Maven project với các dependencies:
- **Spring Boot 3.2.x** - Framework chính
- **Spring Web** - REST API
- **Spring Data JPA** - ORM & Repository
- **Spring Data Redis** - Redis integration
- **Flyway** - Database migration
- **PostgreSQL Driver** - Database driver
- **Lombok** - Reduce boilerplate code
- **SpringDoc OpenAPI** - Swagger UI documentation
- **Spring Boot DevTools** - Development productivity

#### [NEW] [application.yml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/resources/application.yml)
Cấu hình application với profiles:
- Database connection (PostgreSQL)
- Redis connection
- Flyway configuration
- Server settings

---

### 2. Database Migration (Flyway)

#### [NEW] [V1__create_todo_table.sql](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/resources/db/migration/V1__create_todo_table.sql)
```sql
-- Migration tạo bảng todos
CREATE TABLE todos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN DEFAULT FALSE,
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### [NEW] [V2__insert_master_data.sql](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/resources/db/migration/V2__insert_master_data.sql)
```sql
-- Master data mẫu cho testing
INSERT INTO todos (title, description, priority) VALUES
('Học Spring Boot', 'Hoàn thành khóa học Spring Boot cơ bản', 'HIGH'),
('Thực hành Docker', 'Làm quen với Docker và Docker Compose', 'MEDIUM'),
('Code review', 'Review code của team members', 'LOW');
```

---

### 3. Domain Layer

#### [NEW] [Todo.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/entity/Todo.java)
Entity class với các fields: id, title, description, completed, priority, createdAt, updatedAt

#### [NEW] [Priority.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/entity/Priority.java)
Enum cho priority levels: LOW, MEDIUM, HIGH

#### [NEW] [TodoRepository.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/repository/TodoRepository.java)
JPA Repository với custom query methods

---

### 4. Service Layer

#### [NEW] [TodoService.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/service/TodoService.java)
Service class với:
- CRUD operations
- **Redis caching** sử dụng `@Cacheable`, `@CacheEvict`, `@CachePut`

---

### 5. API Layer

#### [NEW] [TodoController.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/controller/TodoController.java)
REST Controller với các endpoints:

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/todos` | Lấy tất cả todos |
| GET | `/api/todos/{id}` | Lấy todo theo ID |
| POST | `/api/todos` | Tạo todo mới |
| PUT | `/api/todos/{id}` | Cập nhật todo |
| DELETE | `/api/todos/{id}` | Xóa todo |

#### [NEW] [TodoRequest.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/dto/TodoRequest.java)
DTO cho request body

#### [NEW] [TodoResponse.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/dto/TodoResponse.java)
DTO cho response body

---

### 6. Configuration Classes

#### [NEW] [RedisConfig.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/config/RedisConfig.java)
Redis configuration với custom serializer

#### [NEW] [OpenApiConfig.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/config/OpenApiConfig.java)
Swagger/OpenAPI configuration

---

### 7. Docker Setup

#### [NEW] [Dockerfile](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/Dockerfile)
Multi-stage build:
- Stage 1: Build với Maven
- Stage 2: Runtime với JRE

#### [NEW] [docker-compose.yml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/docker-compose.yml)
Services:
- **app**: Spring Boot application (port 8080)
- **postgres**: PostgreSQL 15 (port 5432)
- **redis**: Redis 7 (port 6379)

#### [NEW] [.dockerignore](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/.dockerignore)
Ignore unnecessary files for Docker build

---

### 8. Documentation

#### [NEW] [README.md](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/README.md)
Comprehensive README bao gồm:
- Giới thiệu project
- Kiến trúc hệ thống (với diagram)
- Giải thích các thư viện và dependencies
- Hướng dẫn cài đặt và chạy
- API documentation
- Cấu trúc thư mục
- Best practices

#### [NEW] [docs/ARCHITECTURE.md](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/docs/ARCHITECTURE.md)
Chi tiết về:
- Layered architecture
- Data flow
- Caching strategy
- Database migration strategy

---

## Project Structure

```
springboot-sample-maven/
├── src/
│   └── main/
│       ├── java/com/example/todo/
│       │   ├── TodoApplication.java
│       │   ├── config/
│       │   │   ├── RedisConfig.java
│       │   │   └── OpenApiConfig.java
│       │   ├── controller/
│       │   │   └── TodoController.java
│       │   ├── dto/
│       │   │   ├── TodoRequest.java
│       │   │   └── TodoResponse.java
│       │   ├── entity/
│       │   │   ├── Todo.java
│       │   │   └── Priority.java
│       │   ├── repository/
│       │   │   └── TodoRepository.java
│       │   └── service/
│       │       └── TodoService.java
│       └── resources/
│           ├── application.yml
│           └── db/migration/
│               ├── V1__create_todo_table.sql
│               └── V2__insert_master_data.sql
├── docs/
│   └── ARCHITECTURE.md
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```

---

## Verification Plan

### Automated Tests

1. **Build verification**
```bash
# Build Maven project
cd /Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven
./mvnw clean compile
```

2. **Docker Compose verification**
```bash
# Start all services
docker-compose up -d

# Check services are running
docker-compose ps

# Check application health
curl http://localhost:8080/actuator/health
```

3. **API Testing**
```bash
# Create a todo
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Test Todo","description":"Testing","priority":"HIGH"}'

# Get all todos
curl http://localhost:8080/api/todos

# Get todo by ID
curl http://localhost:8080/api/todos/1

# Update todo
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Updated Todo","completed":true}'

# Delete todo
curl -X DELETE http://localhost:8080/api/todos/1
```

### Manual Verification

1. **Swagger UI**: Truy cập http://localhost:8080/swagger-ui.html để xem API documentation
2. **Database migration**: Kiểm tra bảng `flyway_schema_history` trong PostgreSQL
3. **Redis caching**: 
   - Gọi GET API lần đầu → check logs thấy query database
   - Gọi GET API lần 2 → không thấy query (cache hit)

---

## Technology Stack Summary

| Thư viện | Phiên bản | Mục đích |
|----------|-----------|----------|
| Spring Boot | 3.2.x | Framework chính |
| Spring Web | - | REST API |
| Spring Data JPA | - | ORM & Repository pattern |
| Spring Data Redis | - | Redis caching integration |
| Flyway | 9.x | Database migration |
| PostgreSQL | 15 | Relational database |
| Redis | 7 | In-memory caching |
| Lombok | 1.18.x | Reduce boilerplate |
| SpringDoc OpenAPI | 2.x | Swagger UI |
