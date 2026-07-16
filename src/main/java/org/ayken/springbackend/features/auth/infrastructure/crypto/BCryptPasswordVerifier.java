package org.ayken.springbackend.features.auth.infrastructure.crypto;

import org.ayken.springbackend.features.auth.models.Password;
import org.ayken.springbackend.features.auth.models.PasswordHash;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordVerifier {

    private final BCryptPasswordEncoder encoder;

    public BCryptPasswordVerifier(BCryptPasswordEncoder encoder) {
        this.encoder = encoder;
    }

    public PasswordHash hash(Password password) {
        return new PasswordHash(encoder.encode(password.value()));
    }

    public boolean verify(Password password, PasswordHash hash) {
        return encoder.matches(password.value(), hash.value());
    }
}
