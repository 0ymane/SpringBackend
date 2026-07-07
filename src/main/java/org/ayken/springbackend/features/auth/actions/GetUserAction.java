package org.ayken.springbackend.features.auth.actions;


import lombok.extern.slf4j.Slf4j;
import org.ayken.springbackend.core.exceptions.InsufficientPermissionsException;
import org.ayken.springbackend.features.auth.dtos.UserResponseDTO;
import org.ayken.springbackend.features.auth.exceptions.UserNotFoundException;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserEntity;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public final class GetUserAction {

    private final UserRepository userRepository;

    public GetUserAction(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDTO execute(Long id, AuthenticatedUser caller) {

        boolean isOwner = caller.id().equals(id);
        boolean isAdmin = caller.role() == Role.ADMIN;

        if (!(isOwner || isAdmin)) {
            log.warn("SECURITY ALERT: User [{}] attempted to view private profile of User [{}]", caller.id(), id);
            throw new InsufficientPermissionsException();
        }

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Fetch failed: User [{}] not found by Caller [{}]", id, caller.id());
                    return new UserNotFoundException(id);
                });

        return new UserResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole()
        );
    }
}
