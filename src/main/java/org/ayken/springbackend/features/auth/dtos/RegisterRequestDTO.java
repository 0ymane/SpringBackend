package org.ayken.springbackend.features.auth.dtos;

import jakarta.validation.constraints.*;

public record RegisterRequestDTO(


        @Size(max = 255, message = "Name must not exceed 255 characters")
        String name,


        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, and one number"
        )
        String password,



        @NotBlank(message = "Confirm password is required")
        String confirmPassword

) {}
