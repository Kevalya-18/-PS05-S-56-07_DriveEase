package com.driveease.gateway.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter
        implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        // ==========================================
        // PUBLIC ENDPOINTS
        // ==========================================

        if (path.startsWith("/api/auth/")
                || path.equals("/actuator/health")
                || path.equals("/actuator/info")) {

            return chain.filter(exchange);
        }

        // ==========================================
        // GET JWT
        // ==========================================

        String authorization =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            return unauthorized(exchange);
        }

        String token =
                authorization.substring(7);

        // ==========================================
        // VALIDATE JWT
        // ==========================================

        try {

            SecretKey key =
                    Keys.hmacShaKeyFor(
                            secret.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            Claims claims =
                    Jwts.parser()
                            .verifyWith(key)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

            // Make sure the token has an email/subject
            if (claims.getSubject() == null) {

                return unauthorized(exchange);
            }

            // Token is valid
            return chain.filter(exchange);

        } catch (Exception e) {

            return unauthorized(exchange);
        }
    }


    // ==========================================
    // 401 UNAUTHORIZED
    // ==========================================

    private Mono<Void> unauthorized(
            ServerWebExchange exchange) {

        exchange.getResponse()
                .setStatusCode(
                        HttpStatus.UNAUTHORIZED
                );

        return exchange.getResponse()
                .setComplete();
    }


    @Override
    public int getOrder() {

        return -100;
    }
}