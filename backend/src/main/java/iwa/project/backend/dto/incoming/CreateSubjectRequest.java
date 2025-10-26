package iwa.project.backend.dto.incoming;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSubjectRequest(@NotBlank @Size(min=3) String name) {
}
