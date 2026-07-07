package org.ayken.springbackend.features.auth.web;

import jakarta.validation.Valid;
import org.ayken.springbackend.features.auth.actions.AuthenticateUserAction;
import org.ayken.springbackend.features.auth.actions.RegisterUserAction;
import org.ayken.springbackend.features.auth.dtos.AuthResponseDTO;
import org.ayken.springbackend.features.auth.dtos.CurrentUserDTO;
import org.ayken.springbackend.features.auth.dtos.LoginRequestDTO;
import org.ayken.springbackend.features.auth.dtos.RegisterRequestDTO;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticateUserAction AuthenticateUserAction;
    private final RegisterUserAction registerUserAction;

    public AuthController(
            AuthenticateUserAction AuthenticateUserAction,
            RegisterUserAction registerUserAction
    ) {
        this.AuthenticateUserAction = AuthenticateUserAction;
        this.registerUserAction = registerUserAction;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(AuthenticateUserAction.execute(request));
    }



    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registerUserAction.execute(request));
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserDTO> me(Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();

        assert user != null;
        CurrentUserDTO response = new CurrentUserDTO(
                user.id(),
                user.email().value(),
                user.name(),
                user.role()
        );

        return ResponseEntity.ok(response);
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
