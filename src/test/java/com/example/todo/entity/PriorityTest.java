package com.example.todo.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests cho Priority enum.
 */
@DisplayName("Priority Enum Tests")
class PriorityTest {

    @Test
    @DisplayName("should have three priority levels")
    void shouldHaveThreePriorityLevels() {
        // Then
        assertThat(Priority.values()).hasSize(3);
    }

    @Test
    @DisplayName("should contain LOW, MEDIUM, HIGH")
    void shouldContainAllPriorityLevels() {
        // Then
        assertThat(Priority.values()).containsExactly(
                Priority.LOW,
                Priority.MEDIUM,
                Priority.HIGH);
    }

    @Test
    @DisplayName("valueOf should return correct enum")
    void valueOfShouldReturnCorrectEnum() {
        // Then
        assertThat(Priority.valueOf("LOW")).isEqualTo(Priority.LOW);
        assertThat(Priority.valueOf("MEDIUM")).isEqualTo(Priority.MEDIUM);
        assertThat(Priority.valueOf("HIGH")).isEqualTo(Priority.HIGH);
    }

    @Test
    @DisplayName("name should return string representation")
    void nameShouldReturnStringRepresentation() {
        // Then
        assertThat(Priority.LOW.name()).isEqualTo("LOW");
        assertThat(Priority.MEDIUM.name()).isEqualTo("MEDIUM");
        assertThat(Priority.HIGH.name()).isEqualTo("HIGH");
    }
}
