package org.ayken.springbackend.features.dashboard.web;

import lombok.extern.slf4j.Slf4j;
import org.ayken.springbackend.features.dashboard.dtos.DashboardResponseDTO;
import org.ayken.springbackend.features.dashboard.infrastructure.DashboardCache;
import org.ayken.springbackend.features.dashboard.models.DashboardMetrics;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardCache cache;

    public DashboardController(DashboardCache cache) {
        this.cache = cache;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DashboardResponseDTO> index(Authentication authentication) {
        log.info("AUDIT: dashboard metrics accessed by={}", authentication.getName());

        DashboardMetrics metrics = cache.get();
        if (metrics == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(DashboardResponseDTO.from(metrics));
    }
}
