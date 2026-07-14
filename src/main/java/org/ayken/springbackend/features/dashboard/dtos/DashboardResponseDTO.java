package org.ayken.springbackend.features.dashboard.dtos;

import org.ayken.springbackend.features.dashboard.models.DashboardMetrics;
import org.ayken.springbackend.features.dashboard.models.ProductTicketCount;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DashboardResponseDTO (
        long totalTickets,
        Map<String, Long> byStatus,
        Map<String, Long> byPriority,
        Map<String, Long> byType,
        List<ProductBreakdown> byProduct,
        long last7Days,
        long last30Days,
        Double avgResolutionHours,
        Instant lastUpdated
) {

    public static DashboardResponseDTO from(DashboardMetrics metrics) {
        return new DashboardResponseDTO(
                metrics.totalTickets(),
                metrics.byStatus(),
                metrics.byPriority(),
                metrics.byType(),
                metrics.byProduct().stream()
                        .map(ProductBreakdown::from)
                        .toList(),
                metrics.last7Days(),
                metrics.last30Days(),
                metrics.avgResolutionHours().orElse(4),
                metrics.computedAt()
        );
    }

    public record ProductBreakdown(Long productId, String productName, long count) {
        static ProductBreakdown from(ProductTicketCount p) {
            return new ProductBreakdown(p.productId(), p.productName(), p.count());
        }
    }
}
