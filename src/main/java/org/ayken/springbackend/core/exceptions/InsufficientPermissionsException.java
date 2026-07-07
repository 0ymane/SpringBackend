package org.ayken.springbackend.core.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class InsufficientPermissionsException extends RuntimeException {

    public InsufficientPermissionsException() {
        super("You do not have permission to perform this action");
    }
}
