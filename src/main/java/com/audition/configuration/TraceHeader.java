package com.audition.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;

public class TraceHeader extends OncePerRequestFilter {

    private final ResponseHeaderInjector injector;

    public TraceHeader(final ResponseHeaderInjector injector) {
        super();
        this.injector = injector;
    }

    @Override
    protected void doFilterInternal(
        final HttpServletRequest request,
        final HttpServletResponse response,
        final FilterChain filterChain
    ) throws ServletException, IOException {

        filterChain.doFilter(request, response);

        // Inject trace-id and span-id AFTER the controller has executed
        injector.inject(response);
    }
}
