package com.example.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Simple per-request logging filter to aid debugging of unexpected 403 responses in load tests.
 */
@Component
public class AccessLogFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(AccessLogFilter.class);

    @Override
    protected void doFilterInternal(@org.springframework.lang.NonNull HttpServletRequest request,
                    @org.springframework.lang.NonNull HttpServletResponse response,
                    @org.springframework.lang.NonNull FilterChain filterChain)
        throws ServletException, IOException {
        long start = System.nanoTime();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String remote = request.getRemoteAddr();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            int status = response.getStatus();
            String ua = request.getHeader("User-Agent");
            log.info("REQ {} {}{} -> status={} time={}ms ip={} UA='{}'", method, uri,
                    (query == null ? "" : ("?" + query)), status, durationMs, remote, ua);

            // Extra diagnostics for unexpected client errors
            if (status >= 400 && status < 500) {
                StringBuilder headersDump = new StringBuilder();
                var names = request.getHeaderNames();
                while (names.hasMoreElements()) {
                    String h = names.nextElement();
                    if (headersDump.length() > 0) headersDump.append("; ");
                    headersDump.append(h).append("=").append(request.getHeader(h));
                }
                log.warn("4xx DEBUG method={} path={} status={} headers=[{}]", method, uri, status, headersDump);
            }
        }
    }
}
