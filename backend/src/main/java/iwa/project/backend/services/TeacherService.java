package iwa.project.backend.services;
import iwa.project.backend.dto.incoming.TeacherUpdateRequest;
import iwa.project.backend.models.Teacher;
import iwa.project.backend.repositories.GradeRepository;
import iwa.project.backend.repositories.SubjectRepository;
import iwa.project.backend.repositories.TeacherRepository;
import iwa.project.backend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TeacherService {
    @Autowired private TeacherRepository teacherRepository;
    @Autowired private GradeRepository gradeRepository;
    @Autowired private SubjectRepository subjectRepository;
    @Autowired private UserRepository userRepository;

    public List<Map<String, Object>> getTeachersPublic() {
        List<Teacher> teachers = teacherRepository.findAll();
        return teachers.stream().map(Teacher::getPublicInfo).toList();
    }
    public List<Map<String, Object>> getTeachersFull() {
        List<Teacher> teachers = teacherRepository.findAll();
        return teachers.stream().map(Teacher::getPrivateInfo).toList();
    }


    public Teacher getById(Long id) {
        return teacherRepository.findById(id).orElse(null);
    }

    public void deleteTeacher(Teacher teacher) {
        gradeRepository.findAll().stream()
                .filter(grade -> grade.getTeacher().getId().equals(teacher.getId()))
                .forEach(g -> {
                    g.setTeacher(null);
                    gradeRepository.save(g);
                });

        subjectRepository.findAll().stream().filter(subject ->
                subject.getTeachers().contains(teacher)).forEach(subject -> {
                    subject.setTeachers(subject.getTeachers().stream().filter(t ->
                            !t.getId().equals(teacher.getId())).collect(Collectors.toList()));
                    subjectRepository.save(subject);
        });
        teacher.setSubjects(new ArrayList<>());
        teacherRepository.delete(teacher);
    }

    public Teacher updateTeacher(Teacher teacher, TeacherUpdateRequest req) {
        if (teacher.getUser() != null) {
            teacher.getUser().setEmail(req.email());
            userRepository.save(teacher.getUser());
        }
        teacher.setFirstName(req.firstName());
        teacher.setLastName(req.lastName());
        teacher.setTitle(req.title());
        teacher.setContactHours(req.contactHours());
        return teacherRepository.save(teacher);
    }
}
