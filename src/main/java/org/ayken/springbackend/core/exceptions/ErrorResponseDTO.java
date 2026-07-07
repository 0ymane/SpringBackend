package org.ayken.springbackend.core.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponseDTO(

        int status,

        String message,

        String code,

        Instant timestamp,

        String path,

        Map<String, String> errors

) {}
