package in.devigo.ilearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClassroomRequest (
        @NotBlank(message = "Classroom name is required")
        @Size(max = 100)
        String name,

        @Size(max = 500)
        String description,

        @NotBlank(message = "Subject is required")
        @Size(max = 100)
        String subject
){}
