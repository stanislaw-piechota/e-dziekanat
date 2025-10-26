package iwa.project.backend.controllers;

import iwa.project.backend.dto.incoming.GradeRequest;
import iwa.project.backend.dto.incoming.CreateSubjectRequest;
import iwa.project.backend.dto.outgoing.MessageResponse;
import iwa.project.backend.models.Student;
import iwa.project.backend.models.Subject;
import iwa.project.backend.models.Teacher;
import iwa.project.backend.models.User;
import iwa.project.backend.repositories.StudentRepository;
import iwa.project.backend.repositories.TeacherRepository;
import iwa.project.backend.services.AuthService;
import iwa.project.backend.services.SubjectService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subject")
@CrossOrigin("http://localhost:4200")
public class SubjectController {
    @Autowired private SubjectService subjectService;
    @Autowired private AuthService authService;
    @Autowired private StudentRepository studentRepository;
    @Autowired private TeacherRepository teacherRepository;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllSubjects() {
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPublicSubject(@PathVariable Long id) {
        Subject subject = subjectService.getSubjectById(id);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+id+" not found")
            );
        }
        return ResponseEntity.ok(subject.getPublicInfo());
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> getFullSubject(@PathVariable Long id) {
        Subject subject = subjectService.getSubjectById(id);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+id+" not found")
            );
        }

        User requester = authService.getRequester();
        if (requester.isTeacher() && !subjectService.checkTeacherInSubject(requester.getTeacher(), subject)){
            return ResponseEntity.ok(subject.getPublicInfo());
        }

        System.out.println(subject.getName());

        return ResponseEntity.ok(subject.getSemiPrivateInfo(List.of(subject.getId())));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createSubject(
            @Valid @RequestBody CreateSubjectRequest req
    ) {
        Subject newSubject = subjectService.createSubject(req.name(), authService.getRequester().getTeacher());
        if (newSubject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with "+req.name()+" already exists")
            );
        }
        return ResponseEntity.ok(newSubject.getSemiPublicInfo());
    }

    @Transactional
    @PutMapping("/{subjectId}/student/{studentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> addStudent(
            @PathVariable Long subjectId,
            @PathVariable Long studentId
    ) {
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+subjectId+" not found")
            );
        }

        User requester = authService.getRequester();
        if (requester.isTeacher() && !subjectService.checkTeacherInSubject(requester.getTeacher(), subject)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new MessageResponse("You have no access to subject with id="+subjectId)
            );
        }

        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Student with id="+studentId+" not found")
            );
        }

        if (subject.getStudents().stream().anyMatch(s -> s.getId().equals(student.getId()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new MessageResponse("Student is already enrolled in this subject")
            );
        }

        Subject updatedSubject = subjectService.addStudentToSubject(subject, student);
        return ResponseEntity.ok(updatedSubject.getSemiPublicInfo());
    }

    @Transactional
    @DeleteMapping("/{subjectId}/student/{studentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<?> removeStudent(
            @PathVariable Long subjectId,
            @PathVariable Long studentId
    ) {
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+subjectId+" not found")
            );
        }

        User requester = authService.getRequester();
        if (requester.isTeacher() && !subjectService.checkTeacherInSubject(requester.getTeacher(), subject)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new MessageResponse("You have no access to subject with id="+subjectId)
            );
        }

        Student student = subject.getStudents().stream()
                .filter(s -> s.getId().equals(studentId)).findFirst().orElse(null);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Student with id="+studentId+" is not enrolled in this subject")
            );
        }

        subjectService.removeStudentFromSubject(subject, student);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new MessageResponse(
                "Student with id="+studentId+" was removed from subject with id="+subjectId));
    }

    @Transactional
    @PutMapping("/{subjectId}/teacher/{teacherId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addTeacher(
            @PathVariable Long subjectId,
            @PathVariable Long teacherId
    ) {
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+subjectId+" not found")
            );
        }

        Teacher teacher = teacherRepository.findById(teacherId).orElse(null);
        if (teacher == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Teacher with id="+teacherId+" not found")
            );
        }

        if (subject.getTeachers().stream().anyMatch(t -> t.getId().equals(teacher.getId()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    new MessageResponse("Teacher is already assigned to this subject")
            );
        }

        Subject updatedSubject = subjectService.addTeacherToSubject(subject, teacher);
        return ResponseEntity.ok(updatedSubject.getSemiPublicInfo());
    }

    @Transactional
    @DeleteMapping("/{subjectId}/teacher/{teacherId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeTeacher(
            @PathVariable Long subjectId,
            @PathVariable Long teacherId
    ) {
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+subjectId+" not found")
            );
        }

        Teacher teacher = subject.getTeachers().stream()
                .filter(t -> t.getId().equals(teacherId)).findFirst().orElse(null);
        if (teacher == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Teacher with id="+teacherId+" is not assigned to this subject")
            );
        }

        subjectService.removeTeacherFromSubject(subject, teacher);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new MessageResponse(
                "Teacher with id="+teacherId+" was removed from subject with id="+subjectId));
    }

    @Transactional
    @PostMapping("/{subjectId}/student/{studentId}/add")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<?> addGrade(@PathVariable Long subjectId, @PathVariable Long studentId,
                                      @Valid @RequestBody GradeRequest req) {
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Subject with id="+subjectId+" not found")
            );
        }

        User requester = authService.getRequester();
        if (!subjectService.checkTeacherInSubject(requester.getTeacher(), subject)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new MessageResponse("You have no access to subject with id="+subjectId)
            );
        }

        Student student = subject.getStudents()
                .stream().filter(s -> s.getId().equals(studentId))
                .findFirst().orElse(null);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new MessageResponse("Student with id="+studentId+" is not enrolled in this subject")
            );
        }

        return ResponseEntity.ok(
                subjectService.registerGrade(req, student, subject, requester.getTeacher()).getSemiPrivateInfo()
        );
    }
}
