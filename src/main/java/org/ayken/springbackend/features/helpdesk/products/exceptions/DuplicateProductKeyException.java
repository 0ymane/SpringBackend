package org.ayken.springbackend.features.helpdesk.products.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateProductKeyException extends RuntimeException {
    public DuplicateProductKeyException(String key) {
        super("A product with key '" + key + "' already exists");
    }
}
