package com.example.todo.controller;

import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Priority;
import com.example.todo.service.TodoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests cho TodoController.
 * 
 * Sử dụng @WebMvcTest để test controller layer một cách độc lập.
 * Service layer được mock.
 */
@WebMvcTest(TodoController.class)
@DisplayName("TodoController Tests")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    private TodoResponse sampleResponse;
    private TodoRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = TodoResponse.builder()
                .id(1L)
                .title("Test Todo")
                .description("Test Description")
                .completed(false)
                .priority(Priority.MEDIUM)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = TodoRequest.builder()
                .title("Test Todo")
                .description("Test Description")
                .priority(Priority.MEDIUM)
                .build();
    }

    // =========================================================================
    // GET /api/todos
    // =========================================================================
    @Nested
    @DisplayName("GET /api/todos")
    class GetAllTodosTests {

        @Test
        @DisplayName("should return all todos with status 200")
        void shouldReturnAllTodos() throws Exception {
            // Given
            TodoResponse todo2 = TodoResponse.builder()
                    .id(2L)
                    .title("Another Todo")
                    .completed(true)
                    .priority(Priority.HIGH)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoService.getAllTodos()).thenReturn(Arrays.asList(sampleResponse, todo2));

            // When & Then
            mockMvc.perform(get("/api/todos"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.data", hasSize(2)))
                    .andExpect(jsonPath("$.data[0].title").value("Test Todo"))
                    .andExpect(jsonPath("$.data[1].title").value("Another Todo"));
        }

        @Test
        @DisplayName("should return empty list when no todos")
        void shouldReturnEmptyList() throws Exception {
            // Given
            when(todoService.getAllTodos()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/todos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(0)));
        }
    }

    // =========================================================================
    // GET /api/todos/{id}
    // =========================================================================
    @Nested
    @DisplayName("GET /api/todos/{id}")
    class GetTodoByIdTests {

        @Test
        @DisplayName("should return todo when exists")
        void shouldReturnTodoWhenExists() throws Exception {
            // Given
            when(todoService.getTodoById(1L)).thenReturn(sampleResponse);

            // When & Then
            mockMvc.perform(get("/api/todos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("Test Todo"));
        }

        @Test
        @DisplayName("should return 404 when todo not found")
        void shouldReturn404WhenNotFound() throws Exception {
            // Given
            when(todoService.getTodoById(99L))
                    .thenThrow(new RuntimeException("Todo not found with id: 99"));

            // When & Then
            mockMvc.perform(get("/api/todos/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Todo not found with id: 99")) // Usually ApiResponse error
                                                                                          // message
                    .andExpect(jsonPath("$.errorCode").value("TODO_NOT_FOUND")); // Check error code if set
        }
    }

    // =========================================================================
    // GET /api/todos/filter/completed
    // =========================================================================
    @Nested
    @DisplayName("GET /api/todos/filter/completed")
    class GetTodosByCompletedTests {

        @Test
        @DisplayName("should return filtered todos by completed status")
        void shouldReturnFilteredTodos() throws Exception {
            // Given
            when(todoService.getTodosByCompleted(true)).thenReturn(List.of(sampleResponse));

            // When & Then
            mockMvc.perform(get("/api/todos/filter/completed")
                    .param("completed", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(1)));
        }
    }

    // =========================================================================
    // GET /api/todos/filter/priority
    // =========================================================================
    @Nested
    @DisplayName("GET /api/todos/filter/priority")
    class GetTodosByPriorityTests {

        @Test
        @DisplayName("should return filtered todos by priority")
        void shouldReturnFilteredTodosByPriority() throws Exception {
            // Given
            when(todoService.getTodosByPriority(Priority.HIGH)).thenReturn(List.of(sampleResponse));

            // When & Then
            mockMvc.perform(get("/api/todos/filter/priority")
                    .param("priority", "HIGH"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(1)));
        }
    }

    // =========================================================================
    // GET /api/todos/search
    // =========================================================================
    @Nested
    @DisplayName("GET /api/todos/search")
    class SearchTodosTests {

        @Test
        @DisplayName("should return searched todos by keyword")
        void shouldReturnSearchedTodos() throws Exception {
            // Given
            when(todoService.searchTodos("test")).thenReturn(List.of(sampleResponse));

            // When & Then
            mockMvc.perform(get("/api/todos/search")
                    .param("keyword", "test"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(1)))
                    .andExpect(jsonPath("$.data[0].title", containsStringIgnoringCase("test")));
        }
    }

    // =========================================================================
    // POST /api/todos
    // =========================================================================
    @Nested
    @DisplayName("POST /api/todos")
    class CreateTodoTests {

        @Test
        @DisplayName("should create todo and return 201")
        void shouldCreateTodoAndReturn201() throws Exception {
            // Given
            when(todoService.createTodo(any(TodoRequest.class))).thenReturn(sampleResponse);

            // When & Then
            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("Test Todo"));
        }

        @Test
        @DisplayName("should return 400 when title is blank")
        void shouldReturn400WhenTitleBlank() throws Exception {
            // Given
            TodoRequest invalidRequest = TodoRequest.builder()
                    .title("")
                    .build();

            // When & Then
            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.data.title").exists()); // validation errors in data field
        }

        @Test
        @DisplayName("should return 400 when title is null")
        void shouldReturn400WhenTitleNull() throws Exception {
            // Given
            TodoRequest invalidRequest = TodoRequest.builder()
                    .description("No title")
                    .build();

            // When & Then
            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================================
    // PUT /api/todos/{id}
    // =========================================================================
    @Nested
    @DisplayName("PUT /api/todos/{id}")
    class UpdateTodoTests {

        @Test
        @DisplayName("should update todo and return 200")
        void shouldUpdateTodoAndReturn200() throws Exception {
            // Given
            TodoResponse updatedResponse = TodoResponse.builder()
                    .id(1L)
                    .title("Updated Title")
                    .completed(true)
                    .priority(Priority.HIGH)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoService.updateTodo(eq(1L), any(TodoRequest.class))).thenReturn(updatedResponse);

            // When & Then
            mockMvc.perform(put("/api/todos/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.title").value("Updated Title"));
        }

        @Test
        @DisplayName("should return 404 when updating non-existent todo")
        void shouldReturn404WhenUpdatingNonExistent() throws Exception {
            // Given
            when(todoService.updateTodo(eq(99L), any(TodoRequest.class)))
                    .thenThrow(new RuntimeException("Todo not found with id: 99"));

            // When & Then
            mockMvc.perform(put("/api/todos/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isNotFound());
        }
    }

    // =========================================================================
    // PATCH /api/todos/{id}/toggle
    // =========================================================================
    @Nested
    @DisplayName("PATCH /api/todos/{id}/toggle")
    class ToggleCompletedTests {

        @Test
        @DisplayName("should toggle completed status and return 200")
        void shouldToggleCompletedAndReturn200() throws Exception {
            // Given
            TodoResponse toggledResponse = TodoResponse.builder()
                    .id(1L)
                    .title("Test Todo")
                    .completed(true)
                    .priority(Priority.MEDIUM)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoService.toggleCompleted(1L)).thenReturn(toggledResponse);

            // When & Then
            mockMvc.perform(patch("/api/todos/1/toggle"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.completed").value(true));
        }
    }

    // =========================================================================
    // DELETE /api/todos/{id}
    // =========================================================================
    @Nested
    @DisplayName("DELETE /api/todos/{id}")
    class DeleteTodoTests {

        @Test
        @DisplayName("should delete todo and return 204")
        void shouldDeleteTodoAndReturn204() throws Exception {
            // Given
            doNothing().when(todoService).deleteTodo(1L);

            // When & Then
            mockMvc.perform(delete("/api/todos/1"))
                    .andExpect(status().isOk()) // Changed to 200 OK with formatted body
                    .andExpect(jsonPath("$.status").value(204));
            verify(todoService, times(1)).deleteTodo(1L);
        }

        @Test
        @DisplayName("should return 404 when deleting non-existent todo")
        void shouldReturn404WhenDeletingNonExistent() throws Exception {
            // Given
            doThrow(new RuntimeException("Todo not found with id: 99"))
                    .when(todoService).deleteTodo(99L);

            // When & Then
            mockMvc.perform(delete("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
