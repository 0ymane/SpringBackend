package org.ayken.springbackend.features.dashboard.actions;

import org.ayken.springbackend.features.dashboard.exceptions.DashboardMetricsUnavailableException;
import org.ayken.springbackend.features.dashboard.infrastructure.DashboardCache;
import org.ayken.springbackend.features.dashboard.models.DashboardMetrics;
import org.springframework.stereotype.Component;

@Component
public final class GetDashboardMetricsAction {

    private final DashboardCache cache;

    public GetDashboardMetricsAction(DashboardCache cache) {
        this.cache = cache;
    }

    public DashboardMetrics execute() {
        DashboardMetrics metrics = cache.get();
        if (metrics == null) {
            throw new DashboardMetricsUnavailableException();
        }
        return metrics;
    }
}
