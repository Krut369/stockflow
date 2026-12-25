package io.github.krut369.stockflow.auth;

import io.github.krut369.stockflow.user.Role;

/** The signed-in user, rebuilt from the JWT on every request. */
public record CurrentUser(Long id, String email, String fullName, Role role) {
}
