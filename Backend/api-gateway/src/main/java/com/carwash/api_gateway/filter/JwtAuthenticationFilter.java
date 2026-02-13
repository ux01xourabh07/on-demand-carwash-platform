package com.carwash.api_gateway.filter;

import com.carwash.api_gateway.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;



    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        logger.info("Incoming request path: {}", path);

        if (path.contains("/auth/api/v1/auth/signin")
                || path.contains("/auth/api/v1/auth/signup")
                || path.contains("/auth/api/v1/auth/verify-password") ) {
            logger.info("Public endpoint accessed: {}", path);
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("Missing or invalid Authorization header");
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            logger.warn("Invalid JWT token");
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String role = jwtUtil.getRoleFromToken(token);
        logger.info("Authenticated role: {}", role);

        switch (role) {
            case "ADMIN":
                logger.info("Access granted to ADMIN");
                return chain.filter(exchange);

            case "CUSTOMER":
                if (path.startsWith("/order/api/v1/plans/id/")
                        || ( ! path.startsWith("/customer/api/v1/register") &&!path.startsWith("/customer/api/v1/deactivate/") && !path.startsWith("/customer/api/v1/activate/") && path.startsWith("/customer/api/v1/"))
                        || path.startsWith("/payment/")
                        || path.startsWith("/auth/api/v1/verify-password")
                ) {
                    logger.info("Access granted to CUSTOMER for path: {}", path);
                    return chain.filter(exchange);
                }
                break;

            case "WASHER":
                if (path.startsWith("/washer/api/v1/update/username/") ||
                        path.startsWith("/washer/api/v1/orders/") ||
                        path.startsWith("/washer/api/v1/get/car/") ||
                        path.startsWith("/washer/api/v1/username/")) {
                    logger.info("Access granted to WASHER for path: {}", path);
                    return chain.filter(exchange);
                }
                break;


            default:
                logger.warn("Unknown role or access denied: {}", role);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
        }

        logger.warn("Access denied for role: {} on path: {}", role, path);
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
