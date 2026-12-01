package org.example.shortener.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final RateLimiterService limiter;

    @Value("${app.rate-limit.auth-per-minute:10}")     private int authLimit;
    @Value("${app.rate-limit.create-per-minute:20}")   private int createLimit;
    @Value("${app.rate-limit.redirect-per-minute:120}") private int redirectLimit;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String path = req.getRequestURI();
        String method = req.getMethod();
        String ip = req.getRemoteAddr();
        RateLimiterService.Result result = null;

        if (method.equals("POST") && (path.equals("/api/auth/login") || path.equals("/api/auth/register"))) {
            result = limiter.tryAcquire("auth:" + ip, authLimit, WINDOW);

        } else if (method.equals("POST") && path.equals("/api/urls")) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {      // JwtFilter has already run
                result = limiter.tryAcquire("create:" + auth.getName(), createLimit, WINDOW);
            }

        } else if (method.equals("GET") && path.startsWith("/r/")) {
            result = limiter.tryAcquire("redirect:" + ip, redirectLimit, WINDOW);
        }

        if (result != null && !result.allowed()) {
            res.setStatus(429);
            res.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
            res.setContentType("application/json");
            res.getWriter().write(String.format(
                    "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Too many requests. Try again in %d seconds.\"}",
                    result.retryAfterSeconds()));
            return;
        }
        chain.doFilter(req, res);
    }
}
