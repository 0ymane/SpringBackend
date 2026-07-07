package org.ayken.springbackend.features.auth.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class PasswordMismatchException extends RuntimeException {
    public PasswordMismatchException() {
        super("Password and confirmation password do not match");
    }
}
