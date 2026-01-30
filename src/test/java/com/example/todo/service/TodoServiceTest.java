package com.example.todo.service;

import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.example.todo.dto.TodoFilterRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests cho TodoService.
 * 
 * Sử dụng JUnit 5 + Mockito để test service layer một cách độc lập.
 * Repository được mock để kiểm soát behavior.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService Tests")
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Todo sampleTodo;
    private TodoRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleTodo = Todo.builder()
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
                .completed(false)
                .build();
    }

    // =========================================================================
    // GET ALL TODOS
    // =========================================================================
    @Nested
    @DisplayName("getAllTodos")
    class GetAllTodosTests {

        @Test
        @DisplayName("should return list of all todos")
        void shouldReturnAllTodos() {
            // Given
            Todo todo2 = Todo.builder()
                    .id(2L)
                    .title("Another Todo")
                    .completed(true)
                    .priority(Priority.HIGH)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoRepository.findAll()).thenReturn(Arrays.asList(sampleTodo, todo2));

            // When
            List<TodoResponse> result = todoService.getAllTodos();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getTitle()).isEqualTo("Test Todo");
            assertThat(result.get(1).getTitle()).isEqualTo("Another Todo");
            verify(todoRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("should return empty list when no todos exist")
        void shouldReturnEmptyListWhenNoTodos() {
            // Given
            when(todoRepository.findAll()).thenReturn(List.of());

            // When
            List<TodoResponse> result = todoService.getAllTodos();

            // Then
            assertThat(result).isEmpty();
            verify(todoRepository, times(1)).findAll();
        }
    }

    // =========================================================================
    // GET TODO BY ID
    // =========================================================================
    @Nested
    @DisplayName("getTodoById")
    class GetTodoByIdTests {

        @Test
        @DisplayName("should return todo when exists")
        void shouldReturnTodoWhenExists() {
            // Given
            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));

            // When
            TodoResponse result = todoService.getTodoById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Test Todo");
            verify(todoRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("should throw exception when todo not found")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> todoService.getTodoById(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Todo not found with id: 99");
            verify(todoRepository, times(1)).findById(99L);
        }
    }

    // =========================================================================
    // GET TODOS BY COMPLETED
    // =========================================================================
    @Nested
    @DisplayName("getTodosByCompleted")
    class GetTodosByCompletedTests {

        @Test
        @DisplayName("should return completed todos")
        void shouldReturnCompletedTodos() {
            // Given
            Todo completedTodo = Todo.builder()
                    .id(2L)
                    .title("Completed")
                    .completed(true)
                    .priority(Priority.LOW)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoRepository.findByCompleted(true)).thenReturn(List.of(completedTodo));

            // When
            List<TodoResponse> result = todoService.getTodosByCompleted(true);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCompleted()).isTrue();
        }

        @Test
        @DisplayName("should return incomplete todos")
        void shouldReturnIncompleteTodos() {
            // Given
            when(todoRepository.findByCompleted(false)).thenReturn(List.of(sampleTodo));

            // When
            List<TodoResponse> result = todoService.getTodosByCompleted(false);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCompleted()).isFalse();
        }
    }

    // =========================================================================
    // GET TODOS BY PRIORITY
    // =========================================================================
    @Nested
    @DisplayName("getTodosByPriority")
    class GetTodosByPriorityTests {

        @Test
        @DisplayName("should return todos by priority")
        void shouldReturnTodosByPriority() {
            // Given
            when(todoRepository.findByPriority(Priority.HIGH)).thenReturn(List.of(sampleTodo));

            // When
            List<TodoResponse> result = todoService.getTodosByPriority(Priority.HIGH);

            // Then
            assertThat(result).hasSize(1);
            verify(todoRepository, times(1)).findByPriority(Priority.HIGH);
        }
    }

    // =========================================================================
    // SEARCH TODOS
    // =========================================================================
    @Nested
    @DisplayName("searchTodos")
    class SearchTodosTests {

        @Test
        @DisplayName("should search todos by keyword")
        void shouldSearchTodosByKeyword() {
            // Given
            when(todoRepository.searchByKeyword("test")).thenReturn(List.of(sampleTodo));

            // When
            List<TodoResponse> result = todoService.searchTodos("test");

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).containsIgnoringCase("test");
            verify(todoRepository, times(1)).searchByKeyword("test");
        }
    }

    // =========================================================================
    // CREATE TODO
    // =========================================================================
    @Nested
    @DisplayName("createTodo")
    class CreateTodoTests {

        @Test
        @DisplayName("should create new todo")
        void shouldCreateNewTodo() {
            // Given
            when(todoRepository.save(any(Todo.class))).thenReturn(sampleTodo);

            // When
            TodoResponse result = todoService.createTodo(sampleRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTitle()).isEqualTo("Test Todo");
            verify(todoRepository, times(1)).save(any(Todo.class));
        }

        @Test
        @DisplayName("should use default values when not provided")
        void shouldUseDefaultValues() {
            // Given
            TodoRequest minimalRequest = TodoRequest.builder()
                    .title("Minimal Todo")
                    .build();

            Todo savedTodo = Todo.builder()
                    .id(1L)
                    .title("Minimal Todo")
                    .completed(false)
                    .priority(Priority.MEDIUM)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

            // When
            TodoResponse result = todoService.createTodo(minimalRequest);

            // Then
            assertThat(result.getCompleted()).isFalse();
            assertThat(result.getPriority()).isEqualTo(Priority.MEDIUM);
        }
    }

    // =========================================================================
    // UPDATE TODO
    // =========================================================================
    @Nested
    @DisplayName("updateTodo")
    class UpdateTodoTests {

        @Test
        @DisplayName("should update existing todo")
        void shouldUpdateExistingTodo() {
            // Given
            TodoRequest updateRequest = TodoRequest.builder()
                    .title("Updated Title")
                    .completed(true)
                    .build();

            Todo updatedTodo = Todo.builder()
                    .id(1L)
                    .title("Updated Title")
                    .completed(true)
                    .priority(Priority.MEDIUM)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
            when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

            // When
            TodoResponse result = todoService.updateTodo(1L, updateRequest);

            // Then
            assertThat(result.getTitle()).isEqualTo("Updated Title");
            assertThat(result.getCompleted()).isTrue();
            verify(todoRepository, times(1)).findById(1L);
            verify(todoRepository, times(1)).save(any(Todo.class));
        }

        @Test
        @DisplayName("should throw exception when updating non-existent todo")
        void shouldThrowExceptionWhenUpdatingNonExistent() {
            // Given
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> todoService.updateTodo(99L, sampleRequest))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Todo not found with id: 99");
        }

        @Test
        @DisplayName("should only update provided fields (partial update)")
        void shouldOnlyUpdateProvidedFields() {
            // Given
            TodoRequest partialUpdate = TodoRequest.builder()
                    .title("New Title Only")
                    .build();

            Todo originalTodo = Todo.builder()
                    .id(1L)
                    .title("Original Title")
                    .description("Original Description")
                    .completed(false)
                    .priority(Priority.HIGH)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(todoRepository.findById(1L)).thenReturn(Optional.of(originalTodo));
            when(todoRepository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            TodoResponse result = todoService.updateTodo(1L, partialUpdate);

            // Then
            assertThat(result.getTitle()).isEqualTo("New Title Only");
            assertThat(result.getDescription()).isEqualTo("Original Description");
            assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        }
    }

    // =========================================================================
    // DELETE TODO
    // =========================================================================
    @Nested
    @DisplayName("deleteTodo")
    class DeleteTodoTests {

        @Test
        @DisplayName("should delete existing todo")
        void shouldDeleteExistingTodo() {
            // Given
            when(todoRepository.existsById(1L)).thenReturn(true);
            doNothing().when(todoRepository).deleteById(1L);

            // When
            todoService.deleteTodo(1L);

            // Then
            verify(todoRepository, times(1)).existsById(1L);
            verify(todoRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("should throw exception when deleting non-existent todo")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            // Given
            when(todoRepository.existsById(99L)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> todoService.deleteTodo(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Todo not found with id: 99");
            verify(todoRepository, never()).deleteById(any());
        }
    }

    // =========================================================================
    // TOGGLE COMPLETED
    // =========================================================================
    @Nested
    @DisplayName("toggleCompleted")
    class ToggleCompletedTests {

        @Test
        @DisplayName("should toggle completed from false to true")
        void shouldToggleCompletedFalseToTrue() {
            // Given
            sampleTodo.setCompleted(false);
            Todo toggledTodo = Todo.builder()
                    .id(1L)
                    .title("Test Todo")
                    .completed(true)
                    .priority(Priority.MEDIUM)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
            when(todoRepository.save(any(Todo.class))).thenReturn(toggledTodo);

            // When
            TodoResponse result = todoService.toggleCompleted(1L);

            // Then
            assertThat(result.getCompleted()).isTrue();
        }

        @Test
        @DisplayName("should toggle completed from true to false")
        void shouldToggleCompletedTrueToFalse() {
            // Given
            sampleTodo.setCompleted(true);
            Todo toggledTodo = Todo.builder()
                    .id(1L)
                    .title("Test Todo")
                    .completed(false)
                    .priority(Priority.MEDIUM)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
            when(todoRepository.save(any(Todo.class))).thenReturn(toggledTodo);

            // When
            TodoResponse result = todoService.toggleCompleted(1L);

            // Then
            assertThat(result.getCompleted()).isFalse();
        }

        @Test
        @DisplayName("should throw exception when toggling non-existent todo")
        void shouldThrowExceptionWhenTogglingNonExistent() {
            // Given
            when(todoRepository.findById(99L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> todoService.toggleCompleted(99L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Todo not found with id: 99");
        }
    }

    // =========================================================================
    // FILTER TODOS
    // =========================================================================
    @Nested
    @DisplayName("filterTodos")
    class FilterTodosTests {

        @Test
        @DisplayName("should filter todos via repository specification")
        void shouldFilterTodos() {
            // Given
            TodoFilterRequest filter = new TodoFilterRequest();
            filter.setTitle("Test");

            Page<Todo> page = new PageImpl<>(List.of(sampleTodo));
            when(todoRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

            // When
            Page<TodoResponse> result = todoService.filterTodos(filter);

            // Then
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Todo");
            // Verify normalization happened (title trimmed/lowercased? - logic in
            // filter.normalize())
            // But here we verify interaction with repo
            verify(todoRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
        }
    }
}
