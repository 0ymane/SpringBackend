package org.ayken.springbackend.core.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.ayken.springbackend.features.auth.models.AuthenticatedUser;
import org.jspecify.annotations.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            @NonNull AccessDeniedException accessDeniedException
    ) throws IOException {
        String principal = resolvePrincipal();

        log.warn("AUDIT: unauthorized access attempt by={} to={} {}",
                principal, request.getMethod(), request.getRequestURI());

        response.setStatus(403);
        response.setContentType("application/json");
        response.getWriter().write("""
                {"status":403,"message":"Access denied","code":"FORBIDDEN","timestamp":"%s"}
                """.formatted(Instant.now()));
    }

    private String resolvePrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        if (authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return String.valueOf(user.email());
        }
        return authentication.getName();
    }
}
