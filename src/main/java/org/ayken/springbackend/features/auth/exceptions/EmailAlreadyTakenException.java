package org.ayken.springbackend.features.auth.exceptions;

import org.ayken.springbackend.features.auth.models.Email;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;



@ResponseStatus(HttpStatus.CONFLICT)
public class EmailAlreadyTakenException extends RuntimeException {
    public EmailAlreadyTakenException(String email) {
        super("Email already taken: " + email);
    }
}
