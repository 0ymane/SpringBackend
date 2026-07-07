package org.ayken.springbackend.features.auth.web;

import jakarta.validation.Valid;
import org.ayken.springbackend.features.auth.actions.GetUserAction;
import org.ayken.springbackend.features.auth.actions.ListAllUsersAction;
import org.ayken.springbackend.features.auth.actions.UpdateUserProfileAction;
import org.ayken.springbackend.features.auth.actions.UpdateUserRoleAction;
import org.ayken.springbackend.features.auth.dtos.UpdateProfileRequestDTO;
import org.ayken.springbackend.features.auth.dtos.UpdateRoleRequestDTO;
import org.ayken.springbackend.features.auth.dtos.UserResponseDTO;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final ListAllUsersAction listUsersAction;
    private final GetUserAction getUserAction;
    private final UpdateUserProfileAction updateUserProfileAction;
    private final UpdateUserRoleAction updateUserRoleAction;

    public UserController(
            ListAllUsersAction listUsersAction,
            GetUserAction getUserAction,
            UpdateUserProfileAction updateUserProfileAction,
            UpdateUserRoleAction updateUserRoleAction
    ) {
        this.listUsersAction = listUsersAction;
        this.getUserAction = getUserAction;
        this.updateUserProfileAction = updateUserProfileAction;
        this.updateUserRoleAction = updateUserRoleAction;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> list(@AuthenticationPrincipal AuthenticatedUser caller) {
        return ResponseEntity.ok(listUsersAction.execute(caller));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> get(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser caller) {
        return ResponseEntity.ok(getUserAction.execute(id, caller));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProfileRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        return ResponseEntity.ok(updateUserProfileAction.execute(id, caller, request.name()));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponseDTO> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser caller
    ) {
        return ResponseEntity.ok(updateUserRoleAction.execute(id, caller, request.role()));
    }
}
