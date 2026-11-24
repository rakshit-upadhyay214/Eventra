package com.project.eventra.util;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public final class JwtUtil {

    private JwtUtil() {
    }

    /** The Keycloak user id ("sub" claim), which is also the id of our local User row. */
    public static UUID parseUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
