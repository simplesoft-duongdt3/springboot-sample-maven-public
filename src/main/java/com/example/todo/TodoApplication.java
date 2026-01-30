package com.example.todo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main Application Class - Entry point của ứng dụng Spring Boot.
 * 
 * <h2>Các Annotations:</h2>
 * <ul>
 *   <li>{@code @SpringBootApplication}: Annotation tổng hợp bao gồm:
 *     <ul>
 *       <li>{@code @Configuration}: Đánh dấu class là nguồn cấu hình Bean</li>
 *       <li>{@code @EnableAutoConfiguration}: Tự động cấu hình Spring Boot</li>
 *       <li>{@code @ComponentScan}: Tự động scan và đăng ký các Bean trong package</li>
 *     </ul>
 *   </li>
 *   <li>{@code @EnableCaching}: Kích hoạt Spring Cache abstraction, cho phép sử dụng
 *       các annotations như @Cacheable, @CacheEvict, @CachePut</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
public class TodoApplication {

    /**
     * Main method - Khởi động ứng dụng Spring Boot.
     * 
     * <p>Spring Boot sẽ tự động:</p>
     * <ul>
     *   <li>Khởi tạo ApplicationContext</li>
     *   <li>Scan và đăng ký các Bean</li>
     *   <li>Cấu hình auto-configuration</li>
     *   <li>Khởi động embedded Tomcat server</li>
     *   <li>Chạy Flyway migrations</li>
     *   <li>Kết nối Redis cache</li>
     * </ul>
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(TodoApplication.class, args);
    }
}
