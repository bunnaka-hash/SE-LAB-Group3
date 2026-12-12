package edu.itc.shop.security;

import java.util.List;

/**
 * What a valid token says about its owner: the user name and the roles, for example
 * {@code new JwtClaims("alice", List.of("ROLE_USER"))}.
 */
public record JwtClaims(String username, List<String> roles) {

    public JwtClaims {
        roles = List.copyOf(roles);
    }
}
