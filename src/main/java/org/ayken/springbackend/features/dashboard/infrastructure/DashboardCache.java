package org.ayken.springbackend.features.dashboard.infrastructure;

import org.ayken.springbackend.features.dashboard.models.DashboardMetrics;
import org.springframework.stereotype.Component;

@Component
public class DashboardCache {

    private volatile DashboardMetrics cached;

    public DashboardMetrics get() {
        return cached;
    }

    public void refresh(DashboardMetrics metrics) {
        this.cached = metrics;
    }
}
