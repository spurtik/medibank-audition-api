package com.audition.configuration;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;


@Component
public class ResponseHeaderInjector {

    // Inject openTelemetry trace and span Ids in the response headers.
    private final Tracer tracer;

    public ResponseHeaderInjector(final Tracer tracer) {
        this.tracer = tracer;
    }

    public void inject(final HttpServletResponse response) {
        final Span currentSpan = tracer.currentSpan();

        if (currentSpan != null) {
            response.addHeader("trace-id", currentSpan.context().traceId());
            response.addHeader("span-id", currentSpan.context().spanId());
        }
    }
}
