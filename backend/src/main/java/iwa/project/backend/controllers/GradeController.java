package iwa.project.backend.controllers;

import iwa.project.backend.dto.incoming.GradeRequest;
import iwa.project.backend.dto.outgoing.MessageResponse;
import iwa.project.backend.models.Grade;
import iwa.project.backend.models.Student;
import iwa.project.backend.models.Teacher;
import iwa.project.backend.repositories.GradeRepository;
import iwa.project.backend.repositories.StudentRepository;
import iwa.project.backend.services.AuthService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/grade")
@CrossOrigin("http://localhost:4200")
public class GradeController {
    @Autowired GradeRepository gradeRepository;
    @Autowired AuthService authService;
    @Autowired StudentRepository studentRepository;

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> updateGrade(@PathVariable Long id, @Valid @RequestBody GradeRequest request){
        Teacher issuer = authService.getRequester().getTeacher();

        Grade grade = gradeRepository.findById(id).orElse(null);
        if (grade == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Grade with id="+id+" not found")
            );
        }

        if (!grade.getTeacher().getId().equals(issuer.getId())){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new MessageResponse("You are not allowed to modify grades issued by other teachers")
            );
        }

        grade.setValue(request.grade());
        grade.setWeight(request.weight());
        grade.setAssignment(request.assignment());
        grade.setComment(request.comment());
        return ResponseEntity.ok(gradeRepository.save(grade).getSemiPrivateInfo());
    }

    @Transactional
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> deleteGrade(@PathVariable Long id){
        Teacher issuer = authService.getRequester().getTeacher();

        Grade grade = gradeRepository.findById(id).orElse(null);
        if (grade == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Grade with id="+id+" not found")
            );
        }

        if (!grade.getTeacher().getId().equals(issuer.getId())){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new MessageResponse("You are not allowed to delete grades issued by other teachers")
            );
        }

        Student student =  studentRepository.findStudentByGradesContaining(grade).orElse(null);
        if (student == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("This grade is not assigned to any student")
            );
        }

        try {
            student.setGrades(student.getGrades().stream().filter(g -> !g.equals(grade)).collect(Collectors.toList()));
            studentRepository.save(student);
            gradeRepository.delete(grade);
        } catch (Exception e) {
            return  ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Error occurred when performing the operation")
            );
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
