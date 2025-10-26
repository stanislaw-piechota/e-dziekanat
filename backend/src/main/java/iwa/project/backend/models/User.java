package iwa.project.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Email
    @Size(min = 6, max = 50)
    private String email;

    @NotBlank
    @Size(min = 8, max = 100)
    @JsonIgnore
    private String password;

    @NotBlank
    private String role;

    @OneToOne
    @JsonIgnore
    private Student student;

    @OneToOne
    @JsonIgnore
    private Teacher teacher;

    public User(String email, String password, Role role) {
        this.email = email;
        this.password = password;
        this.role = role.name();
    }

    public boolean isAdmin() {
        return this.role.equals("ROLE_ADMIN");
    }

    public boolean isTeacher() {
        return this.role.equals("ROLE_TEACHER");
    }

    public boolean isStudent() {
        return this.role.equals("ROLE_STUDENT");
    }
}
