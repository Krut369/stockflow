package io.github.krut369.stockflow.auth;

import io.github.krut369.stockflow.user.Role;
import io.github.krut369.stockflow.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    }

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100, message = "must be at least 8 characters") String password,
            @NotBlank @Size(max = 120) String fullName) {
    }

    public record UserResponse(Long id, String email, String fullName, Role role) {

        static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
        }

        static UserResponse from(CurrentUser user) {
            return new UserResponse(user.id(), user.email(), user.fullName(), user.role());
        }
    }

    public record AuthResponse(String token, long expiresInSeconds, UserResponse user) {
    }
}
