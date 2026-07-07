package org.ayken.springbackend.features.auth.actions;

import org.ayken.springbackend.features.auth.dtos.AuthResponseDTO;
import org.ayken.springbackend.features.auth.dtos.RegisterRequestDTO;
import org.ayken.springbackend.features.auth.exceptions.EmailAlreadyTakenException;
import org.ayken.springbackend.features.auth.exceptions.PasswordMismatchException;
import org.ayken.springbackend.features.auth.infrastructure.Jwt.*;
import org.ayken.springbackend.features.auth.infrastructure.crypto.BCryptPasswordVerifier;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.*;
import org.springframework.stereotype.Component;




@Component
public final class RegisterUserAction {

    private final UserRepository userRepository;
    private final BCryptPasswordVerifier passwordVerifier;
    private final JwtService jwtService;

    public RegisterUserAction(
            UserRepository userRepository,
            BCryptPasswordVerifier passwordVerifier,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordVerifier = passwordVerifier;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO execute(RegisterRequestDTO request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new PasswordMismatchException();
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyTakenException(request.email());
        }

        PasswordHash passwordHash = passwordVerifier.hash(new Password(request.password()));

        UserEntity user = userRepository.save(
                new UserEntity(request.email(), passwordHash.value(), request.name())
        );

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
