package org.ayken.springbackend.features.dashboard.models;

import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketMetadataProjection;
import org.ayken.springbackend.features.helpdesk.tickets.models.TicketStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

public record DashboardMetrics(
        long totalTickets,
        Map<String, Long> byStatus,
        Map<String, Long> byPriority,
        Map<String, Long> byType,
        List<ProductTicketCount> byProduct,
        long last7Days,
        long last30Days,
        OptionalDouble avgResolutionHours,
        Instant computedAt
) {

    public static DashboardMetrics compute(
            List<TicketMetadataProjection> tickets,
            Map<Long, String> productNames,
            Instant now
    ) {
        Instant sevenDaysAgo = now.minus(Duration.ofDays(7));
        Instant thirtyDaysAgo = now.minus(Duration.ofDays(30));

        Map<String, Long> byStatus = new HashMap<>();
        Map<String, Long> byPriority = new HashMap<>();
        Map<String, Long> byType = new HashMap<>();
        Map<Long, Long> byProjectId = new HashMap<>();
        long last7 = 0;
        long last30 = 0;
        long totalResolutionHours = 0;
        long doneCount = 0;

        for (TicketMetadataProjection ticket : tickets) {
            byStatus.merge(ticket.getStatus().name(), 1L, Long::sum);
            byPriority.merge(ticket.getPriority().name(), 1L, Long::sum);
            byType.merge(ticket.getType().name(), 1L, Long::sum);
            byProjectId.merge(ticket.getProductId(), 1L, Long::sum);

            if (ticket.getCreatedAt().isAfter(sevenDaysAgo)) last7++;
            if (ticket.getCreatedAt().isAfter(thirtyDaysAgo)) last30++;

            if (ticket.getStatus() == TicketStatus.DONE && ticket.getUpdatedAt() != null) {
                totalResolutionHours += Duration.between(
                        ticket.getCreatedAt(), ticket.getUpdatedAt()
                ).toHours();
                doneCount++;
            }
        }

        List<ProductTicketCount> byProduct = byProjectId.entrySet().stream()
                .map(e -> new ProductTicketCount(
                        e.getKey(),
                        productNames.getOrDefault(e.getKey(), "Unknown"),
                        e.getValue()
                ))
                .sorted((a, b) -> Long.compare(b.count(), a.count()))
                .toList();

        OptionalDouble avgHours = doneCount > 0
                ? OptionalDouble.of((double) totalResolutionHours / doneCount)
                : OptionalDouble.empty();

        return new DashboardMetrics(
                tickets.size(),
                byStatus,
                byPriority,
                byType,
                byProduct,
                last7,
                last30,
                avgHours,
                now
        );
    }
}
