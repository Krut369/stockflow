package io.github.krut369.stockflow.auth;

import io.github.krut369.stockflow.auth.AuthDtos.AuthResponse;
import io.github.krut369.stockflow.auth.AuthDtos.LoginRequest;
import io.github.krut369.stockflow.auth.AuthDtos.RegisterRequest;
import io.github.krut369.stockflow.auth.AuthDtos.UserResponse;
import io.github.krut369.stockflow.common.ConflictException;
import io.github.krut369.stockflow.user.Role;
import io.github.krut369.stockflow.user.User;
import io.github.krut369.stockflow.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** New accounts are always STAFF; only the seeded admin can manage the catalogue. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = users.save(new User(request.email().toLowerCase(),
                passwordEncoder.encode(request.password()), request.fullName().trim(), Role.STAFF));
        return respond(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return respond(user);
    }

    private AuthResponse respond(User user) {
        return new AuthResponse(jwtService.issue(user), jwtService.lifetimeSeconds(), UserResponse.from(user));
    }
}
