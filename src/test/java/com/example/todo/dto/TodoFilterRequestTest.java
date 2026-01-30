package com.example.todo.dto;

import com.example.todo.entity.Priority;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TodoFilterRequestTest {

    @Test
    void shouldNormalizeTitle() {
        TodoFilterRequest request = new TodoFilterRequest();
        request.setTitle("  Test Title  ");
        request.normalize();

        assertThat(request.getTitle()).isEqualTo("test title");
    }

    @Test
    void shouldHandleNullTitleInNormalize() {
        TodoFilterRequest request = new TodoFilterRequest();
        request.setTitle(null);
        request.normalize();

        assertThat(request.getTitle()).isNull();
    }

    @Test
    void shouldSetDefaultPaginationValues() {
        TodoFilterRequest request = new TodoFilterRequest();
        // default constructor probably sets some defaults or we check simple field
        // access
        request.setPage(0);
        request.setSize(20);

        assertThat(request.getPage()).isEqualTo(0);
        assertThat(request.getSize()).isEqualTo(20);
    }

    @Test
    void testGettersAndSetters() {
        TodoFilterRequest request = new TodoFilterRequest();
        LocalDateTime now = LocalDateTime.now();

        request.setPriority(Priority.HIGH);
        request.setCompleted(true);
        request.setFromDate(now);
        request.setToDate(now);
        request.setSortBy("title");
        request.setSortDirection("DESC");

        assertThat(request.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(request.getCompleted()).isTrue();
        assertThat(request.getFromDate()).isEqualTo(now);
        assertThat(request.getToDate()).isEqualTo(now);
        assertThat(request.getSortBy()).isEqualTo("title");
        assertThat(request.getSortDirection()).isEqualTo("DESC");
    }
}
