package com.example.todo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Cấu hình OpenAPI/Swagger cho API documentation.
 * 
 * <h2>SpringDoc OpenAPI:</h2>
 * <p>
 * SpringDoc tự động scan các @RestController và generate OpenAPI specification.
 * Swagger UI sẽ hiển thị documentation tại:
 * http://localhost:8080/swagger-ui.html
 * </p>
 * 
 * <h2>Tại sao cần API Documentation?</h2>
 * <ul>
 * <li>Frontend developers biết cách gọi API</li>
 * <li>Tester biết các endpoint và format request/response</li>
 * <li>Documentation luôn sync với code</li>
 * <li>Có thể test API trực tiếp trên Swagger UI</li>
 * <li>Generate API client code cho các ngôn ngữ khác</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Todo Service}")
    private String applicationName;

    /**
     * Cấu hình thông tin OpenAPI specification.
     * 
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Todo Service API")
                        .version("1.0.0")
                        .description("""
                                ## 📝 Todo Service API Documentation

                                REST API để quản lý danh sách công việc (Todo List).

                                ### 🚀 Tính năng:
                                - **CRUD Operations**: Tạo, đọc, cập nhật, xóa todos
                                - **Filtering**: Lọc theo priority, completed status
                                - **Search**: Tìm kiếm theo keyword
                                - **Caching**: Redis cache để tối ưu performance

                                ### 📦 Tech Stack:
                                - Spring Boot 3.2
                                - PostgreSQL
                                - Redis
                                - Flyway
                                - Docker

                                ### 👨‍💻 Dành cho:
                                Fresher training - học cách xây dựng REST API với Spring Boot.
                                """)
                        .contact(new Contact()
                                .name("Example Team")
                                .email("team@example.com")
                                .url("https://github.com/example"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")));
    }
}
