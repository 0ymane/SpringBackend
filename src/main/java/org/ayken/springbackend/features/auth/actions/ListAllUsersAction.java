package org.ayken.springbackend.features.auth.actions;


import lombok.extern.slf4j.Slf4j;
import org.ayken.springbackend.core.exceptions.InsufficientPermissionsException;
import org.ayken.springbackend.features.auth.dtos.UserResponseDTO;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Role;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
public  class ListAllUsersAction {

    private final UserRepository userRepository;

    public ListAllUsersAction(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> execute(AuthenticatedUser caller) {

        if (caller.role() != Role.ADMIN) {
            log.warn("SECURITY ALERT: User [{}] attempted to list all users without ADMIN privileges.", caller.id());
            throw new InsufficientPermissionsException();
        }

        log.info("ADMIN [{}] fetching user list",
                caller.id());

        return userRepository.findAll().stream()
                .map(user -> new UserResponseDTO(
                        user.getId(),
                        user.getEmail(),
                        user.getName(),
                        user.getRole()
                ))
                .toList();
    }
}
