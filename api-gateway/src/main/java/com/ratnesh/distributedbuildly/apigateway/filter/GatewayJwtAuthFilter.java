package com.ratnesh.distributedbuildly.apigateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ratnesh.distributedbuildly.apigateway.config.SecurityProperties;
import com.ratnesh.distributedbuildly.apigateway.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class GatewayJwtAuthFilter implements GlobalFilter, Ordered {

    private final SecurityProperties securityProperties;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    private final JwtService jwtService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
//        URI object = http://localhost:8080/api/v1/account/login?sort=name
        String path = request.getURI().getPath();

        boolean isPublic = securityProperties.getPublicRoutes().stream()
                .anyMatch(s -> antPathMatcher.match(s,path));


        if (isPublic){
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst("Authorization");
        if (header==null || !header.startsWith("Bearer ")){
            log.error("Missing or invalid Authorization header for path : {}", path);
            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);

            return exchange.getResponse().setComplete();
        }

        String token = header.split("Bearer ")[1];

        try {
            jwtService.validateToken(token);
            log.info("Jwt validated for path: {}",path);

        } catch (Exception e) {
            log.error("JWT validation failed: {}",e.getMessage());

            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();

        }

        return chain.filter(exchange);

    }


    @Override
    public int getOrder() {
        return -1;
    }
}
