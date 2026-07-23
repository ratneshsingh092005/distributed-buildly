package com.ratnesh.distributedbuildly.apigateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ratnesh.distributedbuildly.apigateway.config.SecurityProperties;
import com.ratnesh.distributedbuildly.apigateway.service.JwtService;
import com.ratnesh.distributedbuildly.commonlib.error.ApiError;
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
            return sendErrorResponse(exchange,HttpStatus.UNAUTHORIZED,"Missing or invalid Authorization header");

        }

        String token = header.split("Bearer ")[1];

        try {
            jwtService.validateToken(token);
            log.info("Jwt validated for path: {}",path);

        } catch (Exception e) {
            log.error("JWT validation failed: {}",e.getMessage());
            return sendErrorResponse(exchange,HttpStatus.UNAUTHORIZED,e.getMessage());
        }

        return chain.filter(exchange);

    }

    private Mono<Void> sendErrorResponse(ServerWebExchange exchange, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse()
                .getHeaders()
                .setContentType(MediaType.APPLICATION_JSON);
        ApiError apiError = new ApiError(status, message);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(apiError);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            //json
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("Error serializing gateway error response", e);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
