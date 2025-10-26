package iwa.project.backend.services;

import iwa.project.backend.dto.incoming.CreateSubjectRequest;
import iwa.project.backend.dto.incoming.StudentSignUpRequest;
import iwa.project.backend.dto.incoming.StudentUpdateRequest;
import iwa.project.backend.models.Grade;
import iwa.project.backend.models.Student;
import iwa.project.backend.models.User;
import iwa.project.backend.repositories.GradeRepository;
import iwa.project.backend.repositories.StudentRepository;
import iwa.project.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentService {
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private GradeRepository gradeRepository;
    @Autowired private AuthService authService;

    public List<Map<String, Object>> getStudentsPublic() {
        List<Student> students = studentRepository.findAll();
        return students.stream().map(Student::getPublicInfo).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getStudentsFull() {
        List<Student> students = studentRepository.findAll();
        return students.stream().map(Student::getPrivateInfo).collect(Collectors.toList());
    }

    public Student getById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public void deleteStudent(Student student) {
        User user = student.getUser();
        if (user != null) {
            student.setUser(null);
            userRepository.deleteById(user.getId());
        }

        List<Grade> grades = student.getGrades();
        student.setGrades(new ArrayList<>());
        gradeRepository.deleteAll(grades);

        student.getSubjects().forEach(subject -> {
            subject.getStudents().remove(student);
        });

        studentRepository.delete(student);
    }

    public Student updateStudent(Student student, StudentUpdateRequest req){
        student.getUser().setEmail(req.email());
        userRepository.save(student.getUser());
        student.setFirstName(req.firstName());
        student.setLastName(req.lastName());
        student.setMajor(req.major());
        student.setSemester(req.semester());
        return studentRepository.save(student);
    }
}
