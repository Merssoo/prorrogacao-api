package com.prorrogacao_api.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthRateLimitFilter.class);

    private static final Set<String> CREDENTIAL_PATHS = Set.of(
            "/auth/login", "/auth/refresh-token", "/auth/forgot-password/verify-code", "/auth/reset-password");
    private static final Set<String> EMAIL_PATHS = Set.of(
            "/auth/register", "/auth/resend-code", "/auth/forgot-password", "/auth/forgot-password/resend-code");

    private static final int CREDENTIAL_LIMIT_PER_MINUTE = 60;
    private static final int EMAIL_LIMIT_PER_HOUR = 40;

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofHours(2))
            .maximumSize(100_000)
            .build();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String group = resolveGroup(request);
        if (group == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = resolveClientIp(request);
        Bucket bucket = buckets.get(group + ":" + clientIp, key -> newBucket(group));

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }

        log.warn("Rate limit excedido no grupo '{}' para o IP {}", group, clientIp);
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"message\":\"Muitas tentativas. Tente novamente em instantes.\"}");
    }

    private String resolveGroup(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return null;
        }
        String path = request.getRequestURI();
        if (CREDENTIAL_PATHS.stream().anyMatch(path::endsWith)) {
            return "credential";
        }
        if (EMAIL_PATHS.stream().anyMatch(path::endsWith)) {
            return "email";
        }
        return null;
    }

    private Bucket newBucket(String group) {
        Bandwidth limit = "credential".equals(group)
                ? Bandwidth.builder().capacity(CREDENTIAL_LIMIT_PER_MINUTE)
                        .refillGreedy(CREDENTIAL_LIMIT_PER_MINUTE, Duration.ofMinutes(1)).build()
                : Bandwidth.builder().capacity(EMAIL_LIMIT_PER_HOUR)
                        .refillGreedy(EMAIL_LIMIT_PER_HOUR, Duration.ofHours(1)).build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String trueClientIp = request.getHeader("True-Client-IP");
        if (trueClientIp != null && !trueClientIp.isBlank()) {
            return trueClientIp;
        }
        return request.getRemoteAddr();
    }
}
