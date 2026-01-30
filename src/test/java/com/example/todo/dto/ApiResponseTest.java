package com.example.todo.dto;

import com.example.todo.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void shouldCreateSuccessResponse() {
        String data = "Test Data";
        ApiResponse<String> response = ApiResponse.success(data);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.message()).isEqualTo("Operation successful");
        assertThat(response.data()).isEqualTo(data);
        assertThat(response.errorCode()).isNull();
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void shouldCreateCreatedResponse() {
        String data = "Created Data";
        ApiResponse<String> response = ApiResponse.created(data);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.message()).isEqualTo("Created successfully");
        assertThat(response.data()).isEqualTo(data);
    }

    @Test
    void shouldCreateErrorResponse() {
        ApiResponse<Void> response = ApiResponse.error(
                404,
                "Not Found",
                ErrorCode.TODO_NOT_FOUND.getCode(),
                null);

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.message()).isEqualTo("Not Found");
        assertThat(response.errorCode()).isEqualTo("TODO_NOT_FOUND");
    }

    @Test
    void shouldCreateNotFoundResponse() {
        ApiResponse<Void> response = ApiResponse.notFound("Item not found", "NOT_FOUND");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.message()).isEqualTo("Item not found");
        assertThat(response.errorCode()).isEqualTo("NOT_FOUND");
    }

    @Test
    void shouldCreateBadRequestResponse() {
        ApiResponse<Void> response = ApiResponse.badRequest("Bad Request", "BAD_REQ", null);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.message()).isEqualTo("Bad Request");
    }
}
