package com.example.todo.dto;

import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests cho TodoResponse DTO.
 */
@DisplayName("TodoResponse Tests")
class TodoResponseTest {

    @Test
    @DisplayName("fromEntity should convert Todo entity to TodoResponse")
    void fromEntityShouldConvertTodoToResponse() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Todo todo = Todo.builder()
                .id(1L)
                .title("Test Todo")
                .description("Test Description")
                .completed(true)
                .priority(Priority.HIGH)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // When
        TodoResponse response = TodoResponse.fromEntity(todo);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Todo");
        assertThat(response.getDescription()).isEqualTo("Test Description");
        assertThat(response.getCompleted()).isTrue();
        assertThat(response.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(response.getCreatedAt()).isEqualTo(now);
        assertThat(response.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("fromEntity should return null when entity is null")
    void fromEntityShouldReturnNullWhenEntityIsNull() {
        // When
        TodoResponse response = TodoResponse.fromEntity(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    @DisplayName("builder should create TodoResponse with all fields")
    void builderShouldCreateTodoResponse() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        TodoResponse response = TodoResponse.builder()
                .id(1L)
                .title("Builder Test")
                .description("Builder Description")
                .completed(false)
                .priority(Priority.LOW)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // Then
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Builder Test");
    }
}
