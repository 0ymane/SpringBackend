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
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class UpdateUserRoleAction {

    private final UserRepository userRepository;

    public UpdateUserRoleAction(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponseDTO execute(Long targetId, AuthenticatedUser caller, Role newRole) {

        if (caller.role() != Role.ADMIN) {
            log.warn("SECURITY ALERT: User [{}] attempted to elevate/change User [{}] to role [{}] without ADMIN privileges.",
                    caller.id(), targetId, newRole);
            throw new InsufficientPermissionsException();
        }

        UserEntity target = userRepository.findById(targetId)
                .orElseThrow(() -> {
                    log.warn("Role update failed: Target User [{}] not found by Admin [{}]", targetId, caller.id());
                    return new UserNotFoundException(targetId);
                });

        Role oldRole = target.getRole();

        if (oldRole == newRole) {
            log.info("Admin [{}] requested role change for User [{}] but they are already [{}]",
                    caller.id(), targetId, newRole);
        } else {
            target.changeRole(newRole);
            userRepository.save(target);

            log.info("AUDIT: Admin [{}] successfully changed User [{}]'s role from [{}] to [{}]",
                    caller.id(), targetId, oldRole, newRole);
        }


        return new UserResponseDTO(
                target.getId(),
                target.getEmail(),
                target.getName(),
                target.getRole()
        );
    }
}
