package iwa.project.backend.dto.incoming;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GradeRequest(
        @Min(value = 2) @Max(value=5) @NotNull Float grade,
        @Min(value = 0) @Max(value = 1) Float weight,
        @NotBlank String assignment,
        String comment
) {}
