package iwa.project.backend.dto.incoming;

import jakarta.validation.constraints.*;

public record TeacherUpdateRequest(
        @NotBlank @Size(min=6, max=50) @Email String email,
       @NotBlank @Size(min=3, max=30) String firstName,
       @NotBlank @Size(min=3, max=60) String lastName,
       @NotBlank String contactHours,
       @NotBlank String title) {
}
