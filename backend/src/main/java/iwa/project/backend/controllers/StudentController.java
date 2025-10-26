package iwa.project.backend.controllers;

import iwa.project.backend.dto.incoming.CreateSubjectRequest;
import iwa.project.backend.dto.incoming.StudentSignUpRequest;
import iwa.project.backend.dto.incoming.StudentUpdateRequest;
import iwa.project.backend.dto.outgoing.MessageResponse;
import iwa.project.backend.models.Student;
import iwa.project.backend.models.User;
import iwa.project.backend.repositories.UserRepository;
import iwa.project.backend.services.AuthService;
import iwa.project.backend.services.StudentService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student")
@CrossOrigin("http://localhost:4200")
public class StudentController {
    @Autowired private AuthService authService;
    @Autowired private StudentService studentService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getStudent() {
        return ResponseEntity.ok(authService.getRequester().getStudent().getPrivateInfo());
    }

    @PostMapping("/all")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getAllStudents() {
        User requester = authService.getRequester();
        if (requester.getRole().equals("ROLE_TEACHER"))
            return ResponseEntity.ok(studentService.getStudentsPublic());
        return ResponseEntity.ok(studentService.getStudentsFull());
    }

    @Transactional
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        Student student = studentService.getById(id);
        if (student == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Student with id="+id+" not found")
            );
        }

        studentService.deleteStudent(student);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
                new MessageResponse("Student with id="+id+" deleted")
        );
    }

    @Transactional
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentUpdateRequest req) {
        Student student = studentService.getById(id);
        if (student == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Student with id="+id+" not found")
            );
        }

        return ResponseEntity.ok(studentService.updateStudent(student, req).getPrivateInfo());
    }
}
