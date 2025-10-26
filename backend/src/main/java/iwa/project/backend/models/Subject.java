package iwa.project.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Entity
@Table(name="subjects")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Subject {
    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToMany
    private List<Student> students;

    @ManyToMany
    private List<Teacher> teachers;

    public Map<String, Object> getBaseInfo() {
        return Map.of("id", id, "name", name);
    }

    public Map<String, Object> getPublicInfo() {
        return Map.of(
                "id", id,
                "name", name,
                "teachers", teachers.stream().map(Teacher::getPublicInfo).toList()
        );
    }

    public Map<String, Object> getSemiPublicInfo() {
        return Map.of(
                "id", id,
                "name", name,
                "students", students.stream().map(Student::getPublicInfo).toList(),
                "teachers", teachers.stream().map(Teacher::getPublicInfo).toList()
        );
    }

    public Map<String, Object> getSemiPrivateInfo(List<Long> subjectIds) {
        return Map.of(
                "id", id,
                "name", name,
                "teachers", teachers.stream().map(Teacher::getPublicInfo).toList(),
                "students", students.stream().map(student -> student.getSemiPrivateInfo(subjectIds)).toList()
        );
    }

    public Map<String, Object> getPrivateInfo() {
        return Map.of(
                "id", id,
                "name", name,
                "teachers", teachers.stream().map(Teacher::getPrivateInfo).toList(),
                "students", students.stream().map(Student::getPrivateInfo).toList()
        );
    }
}
