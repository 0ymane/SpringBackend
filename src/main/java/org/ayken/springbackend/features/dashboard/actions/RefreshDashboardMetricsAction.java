package org.ayken.springbackend.features.dashboard.actions;

import org.ayken.springbackend.features.dashboard.infrastructure.DashboardCache;
import org.ayken.springbackend.features.dashboard.models.DashboardMetrics;
import org.ayken.springbackend.features.helpdesk.products.infrastructure.persistence.ProductRepository;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketMetadataProjection;
import org.ayken.springbackend.features.helpdesk.tickets.infrastructure.persistence.TicketRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public final class RefreshDashboardMetricsAction {

    private final TicketRepository ticketRepository;
    private final ProductRepository productRepository;
    private final DashboardCache cache;

    public RefreshDashboardMetricsAction(
            TicketRepository ticketRepository,
            ProductRepository productRepository,
            DashboardCache cache
    ) {
        this.ticketRepository = ticketRepository;
        this.productRepository = productRepository;
        this.cache = cache;
    }

    @Scheduled(
            initialDelayString = "${dashboard.refresh.initial-delay-ms:0}",
            fixedRateString = "${dashboard.refresh.ms:300000}"
    )
    public void execute() {
        List<TicketMetadataProjection> tickets = ticketRepository.findAllMetadata();

        Map<Long, String> productNames = productRepository.findAll().stream()
                .collect(Collectors.toMap(p -> p.getId(), p -> p.getName()));

        cache.refresh(DashboardMetrics.compute(tickets, productNames, Instant.now()));
    }
}
