package ir.piana.cloud.financial.micro.cardmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import ir.piana.cloud.financial.micro.cardmanagement.config.ApplicationProperties;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpResponse;
import reactor.core.publisher.Mono;

@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties(ApplicationProperties.class)
public class MicroGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroGatewayApplication.class, args);
    }

    @Bean
    public GlobalFilter dynamicRedirectFilter() {
        return (exchange, chain) -> chain.filter(exchange).then(Mono.fromRunnable(() -> {
            exchange.getResponse().beforeCommit(() -> {
                HttpHeaders headers = exchange.getResponse().getHeaders();
                if (headers.containsKey(HttpHeaders.LOCATION)) {
                    String location = headers.getFirst(HttpHeaders.LOCATION);
                    if (location != null) {
                        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
                        if (route != null) {
                            String servicePrefix = "/" + route.getUri().getHost().toLowerCase(); // e.g., /userservice
                            // Ensure the location includes the gateway prefix
                            if (!location.startsWith(servicePrefix)) {
                                // Remove backend host/port if present
                                location = location.replaceFirst("https?://[^/]+", "");
                                location = servicePrefix + location;
                            }
                            headers.set(HttpHeaders.LOCATION, location);
                        }
                    }
                }
                return Mono.empty();
            });
        }));
    }
}
