package com.skillpath.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 8, max = 72, message = "Password must be at least 8 characters")
            String password,

            @Size(max = 120, message = "Target role cannot exceed 120 characters")
            String targetRole
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record UserProfileResponse(
            Long id,
            String fullName,
            String email,
            String targetRole,
            String bio,
            String githubUrl,
            String linkedinUrl
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            UserProfileResponse user
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
            String fullName,

            @Size(max = 120)
            String targetRole,

            @Size(max = 2000)
            String bio,

            @Size(max = 255)
            String githubUrl,

            @Size(max = 255)
            String linkedinUrl
    ) {}
}
