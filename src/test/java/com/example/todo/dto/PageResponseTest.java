package com.example.todo.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseTest {

    @Test
    void shouldCreateFromSpringPage() {
        // Given
        List<String> content = List.of("Item 1", "Item 2");
        Page<String> page = new PageImpl<>(content, PageRequest.of(0, 10), 2);

        // When
        PageResponse<String> response = PageResponse.fromPage(page);

        // Then
        assertThat(response.content()).hasSize(2);
        assertThat(response.pageNo()).isEqualTo(0);
        assertThat(response.pageSize()).isEqualTo(10);
        assertThat(response.totalElements()).isEqualTo(2);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.last()).isTrue();
    }

    @Test
    void shouldHandleEmptyPage() {
        // Given
        Page<String> page = Page.empty();

        // When
        PageResponse<String> response = PageResponse.fromPage(page);

        // Then
        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isEqualTo(0);
    }
}
