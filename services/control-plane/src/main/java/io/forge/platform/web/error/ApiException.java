package io.forge.platform.web.error;

import org.springframework.http.HttpStatus;

/** Base for errors that map to a stable, machine-readable error code (AI-ready discipline). */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() { return status; }
    public String getCode() { return code; }
}
