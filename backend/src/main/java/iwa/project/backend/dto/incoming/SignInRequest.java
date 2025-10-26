package iwa.project.backend.dto.incoming;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest(@NotBlank @Size(min=6, max=50) @Email String email,
                            @NotBlank @Size(min=8, max=100) String password) {
}
