package org.ayken.springbackend.features.dashboard.exceptions;

public class DashboardMetricsUnavailableException extends RuntimeException {
    public DashboardMetricsUnavailableException() {
        super("Dashboard metrics have not been computed yet");
    }
}
