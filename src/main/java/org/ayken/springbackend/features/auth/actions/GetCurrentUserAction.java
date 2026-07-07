package org.ayken.springbackend.features.auth.actions;

import org.ayken.springbackend.features.auth.dtos.CurrentUserDTO;
import org.ayken.springbackend.features.auth.exceptions.InvalidCredentialsException;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.Email;
import org.springframework.stereotype.Component;

@Component
public final class GetCurrentUserAction {

    private final UserRepository userRepository;

    public GetCurrentUserAction(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CurrentUserDTO execute(Email email) {
        UserEntity user = userRepository.findByEmail(email.value())
                .orElseThrow(InvalidCredentialsException::new);

        return new CurrentUserDTO(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole()
        );
    }
}
