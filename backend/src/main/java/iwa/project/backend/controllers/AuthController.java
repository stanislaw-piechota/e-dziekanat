package iwa.project.backend.controllers;

import iwa.project.backend.controllers.errors.UserAlreadyRegisteredResponse;
import iwa.project.backend.dto.incoming.SignInRequest;
import iwa.project.backend.dto.incoming.StudentSignUpRequest;
import iwa.project.backend.dto.incoming.TeacherSignUpRequest;
import iwa.project.backend.dto.outgoing.MessageResponse;
import iwa.project.backend.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin("http://localhost:4200")
public class AuthController {
    @Autowired
    AuthService authService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody SignInRequest request) {
        try {
            return ResponseEntity
                    .status(HttpStatus.ACCEPTED)
                    .body(authService.authorizeUser(request.email(), request.password()));
        } catch (AuthenticationException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Email or password is incorrect"));
        }
    }

    @PostMapping("/signup/student")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody StudentSignUpRequest request) {
        if (authService.userExistsByEmail(request.email())) {
            return new UserAlreadyRegisteredResponse();
        }

        authService.createStudent(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MessageResponse("New Student registered successfully!"));
    }

    @PostMapping("/signup/teacher")
    public ResponseEntity<?> registerTeacher(@Valid @RequestBody TeacherSignUpRequest request) {
        if (authService.userExistsByEmail(request.email())) {
            return new UserAlreadyRegisteredResponse();
        }

        authService.createTeacher(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MessageResponse("New Teacher registered successfully!"));
    }
}
