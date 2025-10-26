package iwa.project.backend.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "teachers")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min=3, max=30)
    private String firstName;

    @NotBlank @Size(min=3, max=60)
    private String lastName;

    @NotBlank
    private String contactHours;

    @NotBlank
    @Size(min=3, max=20)
    private String title;

    @OneToOne(cascade = CascadeType.ALL, mappedBy = "teacher")
    private User user;

    @ManyToMany(mappedBy = "teachers")
    private List<Subject> subjects;

    public Map<String, Object> getBaseInfo() {
        return  Map.of("id", id,
                "firstName", firstName,
                "lastName", lastName,
                "title", title,
                "email", user != null ? user.getEmail() : "");
    }

    public Map<String, Object> getPublicInfo() {
        return Map.of(
                "id", id,
                "email", user != null ? user.getEmail() : "",
                "firstName", firstName,
                "lastName", lastName,
                "title", title,
                "contactHours", contactHours
        );
    }

    public Map<String, Object> getPrivateInfo() {
        return Map.of(
                "id", id,
                "email", user != null ? user.getEmail() : "",
                "firstName", firstName,
                "lastName", lastName,
                "title", title,
                "contactHours", contactHours,
                "subjects", subjects.stream()
                        .map(subject -> subject.getSemiPrivateInfo(List.of(subject.getId()))).toList()
        );
    }
}
