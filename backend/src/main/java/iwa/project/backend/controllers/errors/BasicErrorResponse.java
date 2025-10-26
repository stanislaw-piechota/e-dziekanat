package iwa.project.backend.controllers.errors;

import iwa.project.backend.dto.outgoing.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class BasicErrorResponse extends ResponseEntity<ErrorResponse> {
    public BasicErrorResponse(String message, HttpStatus status) {
        super(ErrorResponse.from(message, status), status);
    }
}
