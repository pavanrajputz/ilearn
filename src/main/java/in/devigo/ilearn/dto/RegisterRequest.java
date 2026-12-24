package in.devigo.ilearn.dto;

import in.devigo.ilearn.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 254)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8,
        max = 72,
        message = "Password must contains at least 8 characters")
        String password,

        @NotBlank(message = "Roles is required")
        Role role
) {
    public String toString(){
        return "RegisterRequest[password=REDACTED]";
    }
}
