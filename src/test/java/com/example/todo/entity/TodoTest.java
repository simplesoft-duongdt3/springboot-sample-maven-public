package com.example.todo.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests cho Todo entity.
 */
@DisplayName("Todo Entity Tests")
class TodoTest {

    @Test
    @DisplayName("builder should create Todo with default values")
    void builderShouldCreateTodoWithDefaultValues() {
        // When
        Todo todo = Todo.builder()
                .title("Test Todo")
                .build();

        // Then
        assertThat(todo.getTitle()).isEqualTo("Test Todo");
        assertThat(todo.getCompleted()).isFalse(); // Default value
        assertThat(todo.getPriority()).isEqualTo(Priority.MEDIUM); // Default value
    }

    @Test
    @DisplayName("builder should create Todo with all fields")
    void builderShouldCreateTodoWithAllFields() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        Todo todo = Todo.builder()
                .id(1L)
                .title("Full Todo")
                .description("Full Description")
                .completed(true)
                .priority(Priority.HIGH)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // Then
        assertThat(todo.getId()).isEqualTo(1L);
        assertThat(todo.getTitle()).isEqualTo("Full Todo");
        assertThat(todo.getDescription()).isEqualTo("Full Description");
        assertThat(todo.getCompleted()).isTrue();
        assertThat(todo.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(todo.getCreatedAt()).isEqualTo(now);
        assertThat(todo.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("setters should update fields")
    void settersShouldUpdateFields() {
        // Given
        Todo todo = new Todo();

        // When
        todo.setId(1L);
        todo.setTitle("Updated");
        todo.setDescription("Updated Description");
        todo.setCompleted(true);
        todo.setPriority(Priority.LOW);

        // Then
        assertThat(todo.getId()).isEqualTo(1L);
        assertThat(todo.getTitle()).isEqualTo("Updated");
        assertThat(todo.getDescription()).isEqualTo("Updated Description");
        assertThat(todo.getCompleted()).isTrue();
        assertThat(todo.getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    @DisplayName("equals and hashCode should work correctly")
    void equalsAndHashCodeShouldWork() {
        // Given
        Todo todo1 = Todo.builder().id(1L).title("Todo").build();
        Todo todo2 = Todo.builder().id(1L).title("Todo").build();
        Todo todo3 = Todo.builder().id(2L).title("Todo").build();

        // Then
        assertThat(todo1).isEqualTo(todo2);
        assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
        assertThat(todo1).isNotEqualTo(todo3);
    }
}
