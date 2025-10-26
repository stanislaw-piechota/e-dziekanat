package iwa.project.backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "students")
@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(min=3, max=30)
    private String firstName;

    @NotBlank @Size(min=3, max=60)
    private String lastName;

    @Min(value = 1) @Max(value = 7)
    private Integer semester;

    @NotBlank
    private String major;

    @OneToOne(cascade = CascadeType.ALL, mappedBy = "student")
    private User user;

    @ManyToMany(mappedBy = "students")
    private List<Subject> subjects;

    @OneToMany
    List<Grade> grades;

    public Map<String, Object> getPublicInfo() {
        return Map.of(
                "id", user != null ? id : -1,
                "email", user != null ? user.getEmail() : "",
                "firstName", firstName,
                "lastName", lastName,
                "semester", semester,
                "major", major
        );
    }

    public Map<String, Object> getSemiPrivateInfo(List<Long> subjectIds) {
        return Map.of(
                "id", user != null ? id : -1,
                "email", user != null ? user.getEmail() : "",
                "firstName", firstName,
                "lastName", lastName,
                "semester", semester,
                "major", major,
                "subjects", subjects.stream()
                        .filter(subject -> subjectIds.contains(subject.getId()))
                        .map(Subject::getSemiPublicInfo).toList(),
                "grades", grades.stream().filter(grade -> subjectIds.contains(grade.getSubject().getId()))
                        .map(Grade::getSemiPrivateInfo).toList()
        );
    }

    public Map<String, Object> getPrivateInfo() {
        return Map.of(
                "id", user != null ? id : -1,
                "email", user != null ? user.getEmail() : "",
                "firstName", firstName,
                "lastName", lastName,
                "semester", semester,
                "major", major,
                "subjects", subjects.stream().map(Subject::getSemiPublicInfo).toList(),
                "grades", grades.stream().map(Grade::getSemiPrivateInfo).toList()
        );
    }
}
