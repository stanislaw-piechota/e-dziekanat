package iwa.project.backend.dto.incoming;

import iwa.project.backend.models.Role;
import jakarta.validation.constraints.*;

public record TeacherSignUpRequest(@NotBlank @Size(min=6, max=50) @Email String email, @NotNull Role role,
                                   @NotBlank @Size(min=8, max=100) String password,
                                   @NotBlank @Size(min=3, max=30) String firstName,
                                   @NotBlank @Size(min=3, max=60) String lastName,
                                   @NotBlank String title, @NotBlank String contactHours) {
}
