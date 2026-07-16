package org.ayken.springbackend.features.helpdesk.search.dtos;

public record CommandPaletteSearchRequest(
        String query,
        String currentLocation
) {}
