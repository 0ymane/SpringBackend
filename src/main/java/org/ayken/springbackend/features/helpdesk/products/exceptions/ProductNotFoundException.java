package org.ayken.springbackend.features.helpdesk.products.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long ticketId) {
        super("Helpdesk ticket with ID " + ticketId + " was not found.");
    }
}
