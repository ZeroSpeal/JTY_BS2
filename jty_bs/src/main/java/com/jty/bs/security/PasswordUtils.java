package com.jty.bs.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * BCrypt password encoder utility.
 * All user passwords are hashed with BCrypt before storage.
 * Verification uses the built-in salt extraction of BCrypt.
 */
@Component
public class PasswordUtils {

    private final BCryptPasswordEncoder encoder;

    public PasswordUtils() {
        this.encoder = new BCryptPasswordEncoder();
    }

    /** Hash a plain-text password (for registration / password change) */
    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /** Verify a plain-text password against its BCrypt hash (for login) */
    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
