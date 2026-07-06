package io.forge.platform.web.error;

import java.time.Instant;

/** Stable, machine-readable error envelope — readable by the UI and (later) the AI agent. */
public record ApiError(String code, String message, Instant timestamp) {
    public ApiError(String code, String message) {
        this(code, message, Instant.now());
    }
}
