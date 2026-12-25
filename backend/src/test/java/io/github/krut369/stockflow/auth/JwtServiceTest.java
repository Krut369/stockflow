package io.github.krut369.stockflow.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.krut369.stockflow.config.StockflowProperties;
import io.github.krut369.stockflow.user.Role;
import io.github.krut369.stockflow.user.User;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private static StockflowProperties props(String secret, long minutes) {
        return new StockflowProperties(new StockflowProperties.Jwt(secret, minutes),
                new StockflowProperties.Cors(List.of()), new StockflowProperties.Seed("a@b.c", "x", false));
    }

    private static User user() {
        User user = new User("staff@stockflow.dev", "hash", "Sam Staff", Role.STAFF);
        ReflectionTestUtils.setField(user, "id", 7L);
        return user;
    }

    private final JwtService jwt = new JwtService(props("0123456789abcdef0123456789abcdef", 60));

    @Test
    void issuedTokenRoundTrips() {
        CurrentUser parsed = jwt.parse(jwt.issue(user())).orElseThrow();

        assertThat(parsed).isEqualTo(new CurrentUser(7L, "staff@stockflow.dev", "Sam Staff", Role.STAFF));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String foreign = new JwtService(props("ffffffffffffffffffffffffffffffff", 60)).issue(user());

        assertThat(jwt.parse(foreign)).isEmpty();
    }

    @Test
    void expiredTokenIsRejected() {
        String expired = new JwtService(props("0123456789abcdef0123456789abcdef", -1)).issue(user());

        assertThat(jwt.parse(expired)).isEmpty();
    }

    @Test
    void garbageIsRejected() {
        assertThat(jwt.parse("not-a-token")).isEmpty();
    }

    @Test
    void shortSecretFailsFast() {
        assertThatThrownBy(() -> new JwtService(props("too-short", 60)))
                .isInstanceOf(IllegalStateException.class);
    }
}
