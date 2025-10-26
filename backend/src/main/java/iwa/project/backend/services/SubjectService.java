package iwa.project.backend.services;

import iwa.project.backend.dto.incoming.GradeRequest;
import iwa.project.backend.models.*;
import iwa.project.backend.repositories.GradeRepository;
import iwa.project.backend.repositories.StudentRepository;
import iwa.project.backend.repositories.SubjectRepository;
import iwa.project.backend.repositories.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SubjectService {
    @Autowired SubjectRepository subjectRepository;
    @Autowired StudentRepository studentRepository;
    @Autowired TeacherRepository teacherRepository;
    @Autowired GradeRepository gradeRepository;

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id).orElse(null);
    }

    public Subject createSubject(String name, Teacher teacher) {
        if (subjectRepository.existsByName(name)) return null;

        Subject subject = new Subject();
        subject.setName(name);
        subject.setStudents(new ArrayList<>());
        subject.setTeachers(new ArrayList<>());

        if (teacher != null) {
            subject.getTeachers().add(teacher);
            subjectRepository.save(subject);
            teacher.getSubjects().add(subject);
            teacherRepository.save(teacher);
        } else
            subjectRepository.save(subject);

        return subject;
    }

    public List<Map<String, Object>> getAllSubjects() {
        List<Subject> subjects = subjectRepository.findAll();
        return subjects.stream().map(Subject::getPrivateInfo).toList();
    }

    public Boolean checkTeacherInSubject(Teacher teacher, Subject subject) {
        if (teacher == null) return false;
        return subject.getTeachers().stream().anyMatch(t -> t.equals(teacher));
    }

    public Subject addStudentToSubject(Subject subject, Student student) {
        subject.getStudents().add(student);
        student.getSubjects().add(subject);
        studentRepository.save(student);
        return subjectRepository.save(subject);
    }

    public Subject addTeacherToSubject(Subject subject, Teacher teacher) {
        subject.getTeachers().add(teacher);
        teacher.getSubjects().add(subject);
        teacherRepository.save(teacher);
        return subjectRepository.save(subject);
    }

    public void removeStudentFromSubject(Subject subject, Student student) {
        subject.getStudents().remove(student);
        student.getSubjects().remove(subject);
        List<Grade> toRemove = student.getGrades().stream().filter(
                g -> g.getSubject().getId().equals(subject.getId())).toList();
        gradeRepository.deleteAll(toRemove);
        student.getGrades().removeAll(toRemove);
        studentRepository.save(student);
        subjectRepository.save(subject);
    }

    public void removeTeacherFromSubject(Subject subject, Teacher teacher) {
        subject.getTeachers().remove(teacher);
        subject.getStudents().forEach(
                student -> student.getGrades().forEach(
                        grade -> {
                            if (grade.getSubject().getId().equals(subject.getId()) &&
                                grade.getTeacher() != null &&
                                grade.getTeacher().getId().equals(teacher.getId())) {
                                grade.setTeacher(null);
                                gradeRepository.save(grade);
                            }
                        }
                )
        );
        teacher.getSubjects().remove(subject);
        teacherRepository.save(teacher);
        subjectRepository.save(subject);
    }

    public Grade registerGrade(GradeRequest req, Student student, Subject subject, Teacher teacher) {
        Grade grade = new Grade();
        grade.setSubject(subject);
        grade.setTeacher(teacher);
        grade.setValue(req.grade());
        grade.setWeight(req.weight());
        grade.setAssignment(req.assignment());
        grade.setComment(req.comment());
        gradeRepository.save(grade);
        student.getGrades().add(grade);
        studentRepository.save(student);
        return grade;
    }
}
