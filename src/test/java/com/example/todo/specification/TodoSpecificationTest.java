package com.example.todo.specification;

import com.example.todo.dto.TodoFilterRequest;
import com.example.todo.entity.Priority;
import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TodoSpecificationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TodoRepository todoRepository;

    @MockBean
    private RedisConnectionFactory redisConnectionFactory;

    private Todo todo1;
    private Todo todo2;
    private Todo todo3;

    @BeforeEach
    void setUp() {
        todo1 = Todo.builder()
                .title("Learn Spring Boot")
                .description("Basic")
                .priority(Priority.HIGH)
                .completed(false)
                .createdAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now())
                .build();

        todo2 = Todo.builder()
                .title("Learn Docker")
                .description("Containerization")
                .priority(Priority.MEDIUM)
                .completed(true)
                .createdAt(LocalDateTime.now().minusDays(2))
                .updatedAt(LocalDateTime.now())
                .build();

        todo3 = Todo.builder()
                .title("Code Review")
                .description("Urgent")
                .priority(Priority.HIGH)
                .completed(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        entityManager.persist(todo1);
        entityManager.persist(todo2);
        entityManager.persist(todo3);
        entityManager.flush();

        // Workaround for @CreationTimestamp overriding dates
        entityManager.getEntityManager().createNativeQuery("UPDATE todos SET created_at = ?1 WHERE id = ?2")
                .setParameter(1, LocalDateTime.now().minusDays(5))
                .setParameter(2, todo1.getId())
                .executeUpdate();

        entityManager.getEntityManager().createNativeQuery("UPDATE todos SET created_at = ?1 WHERE id = ?2")
                .setParameter(1, LocalDateTime.now().minusDays(2))
                .setParameter(2, todo2.getId())
                .executeUpdate();

        entityManager.clear();
    }

    @Test
    void shouldFilterByTitle() {
        TodoFilterRequest filter = new TodoFilterRequest();
        filter.setTitle("Spring");

        Specification<Todo> spec = TodoSpecification.build(filter);
        List<Todo> results = todoRepository.findAll(spec);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Learn Spring Boot");
    }

    @Test
    void shouldFilterByPriority() {
        TodoFilterRequest filter = new TodoFilterRequest();
        filter.setPriority(Priority.HIGH);

        Specification<Todo> spec = TodoSpecification.build(filter);
        List<Todo> results = todoRepository.findAll(spec);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(Todo::getTitle)
                .containsExactlyInAnyOrder("Learn Spring Boot", "Code Review");
    }

    @Test
    void shouldFilterByCompleted() {
        TodoFilterRequest filter = new TodoFilterRequest();
        filter.setCompleted(true);

        Specification<Todo> spec = TodoSpecification.build(filter);
        List<Todo> results = todoRepository.findAll(spec);

        assertThat(results).hasSize(2); // todo2, todo3
    }

    @Test
    void shouldFilterByDateRange() {
        TodoFilterRequest filter = new TodoFilterRequest();
        // date range covering only todo2 (2 days ago)
        filter.setFromDate(LocalDateTime.now().minusDays(3));
        filter.setToDate(LocalDateTime.now().minusDays(1));

        Specification<Todo> spec = TodoSpecification.build(filter);
        List<Todo> results = todoRepository.findAll(spec);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Learn Docker");
    }

    @Test
    void shouldCombineFilters() {
        TodoFilterRequest filter = new TodoFilterRequest();
        filter.setPriority(Priority.HIGH);
        filter.setCompleted(true);

        Specification<Todo> spec = TodoSpecification.build(filter);
        List<Todo> results = todoRepository.findAll(spec);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTitle()).isEqualTo("Code Review");
    }

    @Test
    void shouldTestIndividualSpecifications() {
        // Test helper methods directly
        List<Todo> titleResults = todoRepository.findAll(TodoSpecification.hasTitle("Docker"));
        assertThat(titleResults).hasSize(1);

        List<Todo> priorityResults = todoRepository.findAll(TodoSpecification.hasPriority(Priority.MEDIUM));
        assertThat(priorityResults).hasSize(1);

        List<Todo> completedResults = todoRepository.findAll(TodoSpecification.isCompleted(false));
        assertThat(completedResults).hasSize(1);

        List<Todo> afterResults = todoRepository
                .findAll(TodoSpecification.createdAfter(LocalDateTime.now().minusHours(1)));
        assertThat(afterResults).hasSize(1); // todo3

        List<Todo> beforeResults = todoRepository
                .findAll(TodoSpecification.createdBefore(LocalDateTime.now().minusDays(3)));
        assertThat(beforeResults).hasSize(1); // todo1
    }

    @Test
    void shouldHandleNullFiltersGivenToIndividualSpecs() {
        // Test null handling in helper methods
        List<Todo> results = todoRepository.findAll(TodoSpecification.hasTitle(null));
        assertThat(results).hasSize(3); // returns all

        results = todoRepository.findAll(TodoSpecification.hasPriority(null));
        assertThat(results).hasSize(3);
    }
}
