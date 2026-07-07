package org.ayken.springbackend.core.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.ayken.springbackend.features.auth.infrastructure.Jwt.JwtService;
import org.ayken.springbackend.features.auth.infrastructure.persistence.UserRepository;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.ayken.springbackend.features.auth.models.Email;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String raw = authorizationHeader.substring(7);

        if (raw.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }


        jwtService.extractEmail(raw).flatMap(email -> userRepository.findByEmail(email.value())).ifPresent(userEntity -> {
            AuthenticatedUser user = new AuthenticatedUser(
                    userEntity.getId(),
                    new Email(userEntity.getEmail()),
                    userEntity.getName(),
                    userEntity.getRole()
            );
            setAuthentication(user);
        });

        filterChain.doFilter(request, response);
    }


    private void setAuthentication(AuthenticatedUser user) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
