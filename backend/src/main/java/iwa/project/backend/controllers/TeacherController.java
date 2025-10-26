package iwa.project.backend.controllers;

import iwa.project.backend.dto.incoming.TeacherUpdateRequest;
import iwa.project.backend.dto.outgoing.MessageResponse;
import iwa.project.backend.models.Teacher;
import iwa.project.backend.services.AuthService;
import iwa.project.backend.services.TeacherService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/teacher")
@CrossOrigin("http://localhost:4200")
public class TeacherController {
    @Autowired private AuthService authService;
    @Autowired private TeacherService teacherService;

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> getTeacher() {
        return ResponseEntity.ok(authService.getRequester().getTeacher().getPrivateInfo());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getAllTeacher() {
        if (authService.getRequester().getRole().equals("ROLE_ADMIN")) {
            return ResponseEntity.ok(teacherService.getTeachersFull());
        }
        return ResponseEntity.ok(teacherService.getTeachersPublic());
    }

    @Transactional
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Teacher with id="+id+" not found")
            );
        }

        teacherService.deleteTeacher(teacher);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
                new MessageResponse("Student with id="+id+" deleted")
        );
    }

    @Transactional
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody TeacherUpdateRequest req) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Teacher with id="+id+" not found")
            );
        }

        return ResponseEntity.ok(teacherService.updateTeacher(teacher, req).getPrivateInfo());
    }
}
