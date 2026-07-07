package org.ayken.springbackend.features.auth.actions;


import lombok.extern.slf4j.Slf4j;
import org.ayken.springbackend.features.auth.dtos.AuthResponseDTO;
import org.ayken.springbackend.features.auth.dtos.LoginRequestDTO;
import org.ayken.springbackend.features.auth.exceptions.InvalidCredentialsException;
import org.ayken.springbackend.features.auth.infrastructure.Jwt.*;
import org.ayken.springbackend.features.auth.infrastructure.crypto.BCryptPasswordVerifier;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.Password;
import org.ayken.springbackend.features.auth.models.PasswordHash;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public final class AuthenticateUserAction {

    private final UserRepository userRepository;
    private final BCryptPasswordVerifier passwordVerifier;
    private final JwtService jwtService;

    public AuthenticateUserAction(
            UserRepository userRepository,
            BCryptPasswordVerifier passwordVerifier,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordVerifier = passwordVerifier;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO execute(LoginRequestDTO request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> {
                    log.warn("Login failed: Unknown email attempted [{}]", request.email());
                    return new InvalidCredentialsException();
                });


        Password password = new Password(request.password());
        PasswordHash storedHash = new PasswordHash(user.getPasswordHash());

        if (!passwordVerifier.verify(password, storedHash)) {
            log.warn("Login failed: Invalid password for email [{}]", request.email());
            throw new InvalidCredentialsException();
        }

        JwtToken token = jwtService.generate(user);

        return new AuthResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getName(),
                token.value(),
                user.getRole(),
                token.expiresAt()
        );
    }
}
