package com.example.todo.dto;

import com.example.todo.entity.Priority;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests cho TodoRequest DTO validation.
 */
@DisplayName("TodoRequest Tests")
class TodoRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("should pass validation with valid title")
    void shouldPassValidationWithValidTitle() {
        // Given
        TodoRequest request = TodoRequest.builder()
                .title("Valid Title")
                .priority(Priority.MEDIUM)
                .build();

        // When
        Set<ConstraintViolation<TodoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when title is blank")
    void shouldFailValidationWhenTitleIsBlank() {
        // Given
        TodoRequest request = TodoRequest.builder()
                .title("")
                .build();

        // When
        Set<ConstraintViolation<TodoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("title"));
    }

    @Test
    @DisplayName("should fail validation when title is null")
    void shouldFailValidationWhenTitleIsNull() {
        // Given
        TodoRequest request = TodoRequest.builder()
                .description("No title")
                .build();

        // When
        Set<ConstraintViolation<TodoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when title exceeds max length")
    void shouldFailValidationWhenTitleExceedsMaxLength() {
        // Given
        String longTitle = "a".repeat(256); // 256 characters
        TodoRequest request = TodoRequest.builder()
                .title(longTitle)
                .build();

        // When
        Set<ConstraintViolation<TodoRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("builder should create TodoRequest with all fields")
    void builderShouldCreateTodoRequest() {
        // When
        TodoRequest request = TodoRequest.builder()
                .title("Test")
                .description("Description")
                .priority(Priority.HIGH)
                .completed(true)
                .build();

        // Then
        assertThat(request.getTitle()).isEqualTo("Test");
        assertThat(request.getDescription()).isEqualTo("Description");
        assertThat(request.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(request.getCompleted()).isTrue();
    }
}
