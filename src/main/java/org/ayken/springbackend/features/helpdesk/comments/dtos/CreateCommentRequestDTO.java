package org.ayken.springbackend.features.helpdesk.comments.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequestDTO (

        @NotBlank(message = "Content is required")
        @Size(max = 50000, message = "Content must not exceed 50000 characters")
        String content,

        Boolean isInternal

) {}
