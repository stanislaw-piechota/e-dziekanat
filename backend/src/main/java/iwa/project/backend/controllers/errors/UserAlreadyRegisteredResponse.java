package iwa.project.backend.controllers.errors;

import org.springframework.http.HttpStatus;

public class UserAlreadyRegisteredResponse extends BasicErrorResponse {
    public UserAlreadyRegisteredResponse() {super("User already registered", HttpStatus.CONFLICT);}
}
