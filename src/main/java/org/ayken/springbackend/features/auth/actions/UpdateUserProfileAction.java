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
public  class UpdateUserProfileAction {

    private final UserRepository userRepository;

    public UpdateUserProfileAction(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponseDTO execute(Long targetId, AuthenticatedUser caller, String newName) {


        if (!caller.id().equals(targetId) && caller.role() != Role.ADMIN) {
            log.warn("SECURITY ALERT: User [{}] attempted to modify profile of User [{}] without ADMIN privileges.", caller.id(), targetId);
            throw new InsufficientPermissionsException();
        }


        UserEntity target = userRepository.findById(targetId)
                .orElseThrow(() -> {
                    log.warn("Profile update failed: Target User [{}] not found by Caller [{}].", targetId, caller.id());
                    return new UserNotFoundException(targetId);
                });

        String oldName = target.getName();


        target.changeName(newName);
        userRepository.save(target);


        if (caller.id().equals(targetId)) {
            log.info("User [{}] updated their own profile name from '{}' to '{}'.", targetId, oldName, newName);
        } else {
            log.info("ADMIN [{}] updated User [{}]'s profile name from '{}' to '{}'.", caller.id(), targetId, oldName, newName);
        }

        return new UserResponseDTO(
                target.getId(),
                target.getEmail(),
                target.getName(),
                target.getRole()
        );
    }
}
