package com.job.api_gateway.filters;

import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Objects;

@Component
public class InMemoryRateLimiterFilter implements GlobalFilter, Ordered {

    private final InMemoryRateLimiter limiter;
    private final String pathPattern;

    // default settings — replace via constructor/bean if you want config-driven values
    public InMemoryRateLimiterFilter() {
        this.limiter = new InMemoryRateLimiter(200, 400);
        this.pathPattern = "/api/bookings";
    }

    // optional constructor for injection
    public InMemoryRateLimiterFilter(InMemoryRateLimiter limiter, String pathPattern) {
        this.limiter = Objects.requireNonNull(limiter);
        this.pathPattern = pathPattern;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (!path.startsWith(pathPattern)) {
            return chain.filter(exchange);
        }

        String key = resolveKeyFromRequest(exchange);
        boolean allowed = limiter.isAllowed(key);
        if (!allowed) {
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }

    private String resolveKeyFromRequest(ServerWebExchange exchange) {
        // 1) prefer explicit user id header
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        if (userId != null && !userId.isBlank()) return "user:" + userId.trim();

        // 2) prefer X-Forwarded-For (first IP)
        List<String> ffs = exchange.getRequest().getHeaders().get("X-Forwarded-For");
        if (ffs != null && !ffs.isEmpty()) {
            String first = ffs.get(0);
            if (first != null && !first.isBlank()) {
                String ip = first.split(",")[0].trim();
                return "ip:" + ip;
            }
        }

        // 3) fallback to remote address
        InetSocketAddress remote = exchange.getRequest().getRemoteAddress();
        if (remote != null && remote.getAddress() != null) {
            return "ip:" + remote.getAddress().getHostAddress();
        }

        // 4) final fallback
        return "anonymous";
    }

    @Override
    public int getOrder() { return -100; }
}
