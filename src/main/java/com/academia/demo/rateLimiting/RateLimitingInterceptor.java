package com.academia.demo.rateLimiting;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

    private static final String LOGIN_PATH = "/auth/login";

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket criarNovoBucket(String metodo, String path) {
        if (LOGIN_PATH.equals(path)) {
            Bandwidth limiteLogin = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(15)));
            return Bucket.builder().addLimit(limiteLogin).build();
        }

        Bandwidth limite = "GET".equalsIgnoreCase(metodo)
                ? Bandwidth.classic(30, Refill.greedy(30, Duration.ofMinutes(1)))
                : Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limite).build();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {


        String metodo = request.getMethod();
        if (!"POST".equalsIgnoreCase(metodo) && !"PATCH".equalsIgnoreCase(metodo)
                && !"DELETE".equalsIgnoreCase(metodo) && !"GET".equalsIgnoreCase(metodo)) {
            return true;
        }

        String path = request.getRequestURI();
        String chave = request.getRemoteAddr() + ":" + metodo.toUpperCase() + ":" + path;

        Bucket bucket = buckets.computeIfAbsent(chave, key -> criarNovoBucket(metodo, path));


        if (bucket.tryConsume(1)) {
            return true;
        }

        response.setStatus(429);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("Muitas requisições. Tente novamente em alguns instantes.");
        return false;
    }
}
