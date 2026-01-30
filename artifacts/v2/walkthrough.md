# Spring Boot 3 Todo Service - Walkthrough

## Tóm tắt

Đã hoàn thành xây dựng **Spring Boot 3.5.9 Todo Service** - template project cho fresher training.

---

## Cấu hình đã cập nhật

| Component | Version |
|-----------|---------|
| Spring Boot | 3.5.9 |
| Java | 17 |
| Flyway | 11.2.0 |
| SpringDoc OpenAPI | 2.8.0 |
| JaCoCo | 0.8.12 |

---

## Unit Tests (JUnit 5)

| Test Class | #Tests | Mô tả |
|------------|--------|-------|
| `TodoServiceTest` | 18 | Service layer tests với Mockito |
| `TodoControllerTest` | 16 | Controller tests với MockMvc |
| `TodoResponseTest` | 3 | DTO conversion tests |
| `TodoRequestTest` | 5 | Validation tests |
| `TodoTest` | 4 | Entity tests |
| `PriorityTest` | 4 | Enum tests |

**Total: 50+ tests** covering CRUD operations, validation, error handling.

---

## Files Created

### Core Application
- [pom.xml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/pom.xml)
- [TodoApplication.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/TodoApplication.java)
- [application.yml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/resources/application.yml)

### Domain & Service
- [Todo.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/entity/Todo.java)
- [TodoRepository.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/repository/TodoRepository.java)
- [TodoService.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/service/TodoService.java)
- [TodoController.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/main/java/com/example/todo/controller/TodoController.java)

### Docker
- [Dockerfile](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/Dockerfile)
- [docker-compose.yml](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/docker-compose.yml)

### Tests
- [TodoServiceTest.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/test/java/com/example/todo/service/TodoServiceTest.java)
- [TodoControllerTest.java](file:///Users/duong/Documents/GitHub/learning-with-ai/springboot-sample-maven/src/test/java/com/example/todo/controller/TodoControllerTest.java)

---

## Build & Test Results

```
✅ Maven build: PASSED
✅ Unit tests: ALL PASSED
✅ Artifacts exported to: artifacts/v1/
```

---

## Quick Start

```bash
# Run tests
mvn clean test

# View coverage report
open target/site/jacoco/index.html

# Start with Docker
docker-compose up -d
```

**API**: http://localhost:8080/api/todos  
**Swagger**: http://localhost:8080/swagger-ui.html
