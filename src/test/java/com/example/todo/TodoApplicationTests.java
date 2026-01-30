package com.example.todo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration test cho main application.
 */
@SpringBootTest
@ActiveProfiles("test")
class TodoApplicationTests {

    @Test
    void contextLoads() {
        // Verify application context loads successfully
    }
}
