package com.smarthealth.gateway.config;

import com.smarthealth.gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
@RequiredArgsConstructor
public class JwtAuthFilter {

    private final JwtUtil jwtUtil;
    private final AuthorizationRouteValidator authValidator;

    @Bean
    public GlobalFilter authenticationFilter() {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();

            // Skip authentication for public endpoints (login/register)
            if (path.contains("/auth/")) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange);
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return unauthorized(exchange);
            }

            //Extract claims and add them as headers for downstream services
            Claims claims = jwtUtil.extractAllClaims(token);

            String userRole = claims.get("role", String.class);

            // ✅ --- NEW AUTHORIZATION STEP ---
            if (!authValidator.isAuthorized(exchange.getRequest(), userRole)) {
                return forbidden(exchange); // 403 Forbidden
            }

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(r -> r.header("X-User-Email", claims.getSubject())
                            .header("X-User-Role", claims.get("role", String.class)))
                    .build();

            return chain.filter(mutatedExchange);
        };
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    private Mono<Void> forbidden(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }
}