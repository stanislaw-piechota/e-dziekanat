package iwa.project.backend.dto.outgoing;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ErrorResponse(String message, int code, String timestamp) {
    public static ErrorResponse from(String message, HttpStatus status) {
        return new ErrorResponse(message, status.value(), Instant.now().toString());
    }
}
