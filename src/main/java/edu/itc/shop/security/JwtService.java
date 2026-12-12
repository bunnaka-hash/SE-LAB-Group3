package edu.itc.shop.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Issues and reads JSON Web Tokens, signed with HMAC-SHA256.
 *
 * <p>A token carries the user name (claim {@code sub}), the roles (claim {@code roles}) and an expiry time.
 * The secret comes from the property {@code shop.jwt.secret} and must be at least 32 bytes long;
 * tokens live for {@code shop.jwt.ttl} (one hour unless configured).
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final Duration ttl;
    private final Clock clock;

    public JwtService(@Value("${shop.jwt.secret}") String secret,
                      @Value("${shop.jwt.ttl:1h}") Duration ttl,
                      Clock clock) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("shop.jwt.secret must be at least 32 bytes long");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.ttl = ttl;
        this.clock = clock;
    }

    /** A signed token for this user, for example {@code issue("admin", List.of("ROLE_ADMIN"))}. */
    public String issue(String username, List<String> roles) {
        Instant now = clock.instant();
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }

    /**
     * Checks the signature and the expiry time of a token and returns its content.
     *
     * @throws JwtException ({@code io.jsonwebtoken.JwtException}) with the message
     *                      {@code "The token has expired"}, or {@code "The token is not valid"} when the
     *                      token is empty, malformed or signed with another key
     */
    public JwtClaims parse(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(key)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new JwtException("The token has expired", ex);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new JwtException("The token is not valid", ex);
        }
        List<?> roles = claims.get("roles", List.class);
        return new JwtClaims(
                claims.getSubject(),
                roles == null ? List.of() : roles.stream().map(String::valueOf).toList());
    }
}
