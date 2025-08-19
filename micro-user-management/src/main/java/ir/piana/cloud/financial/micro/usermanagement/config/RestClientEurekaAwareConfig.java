package ir.piana.cloud.financial.micro.usermanagement.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestClientEurekaAwareConfig {
    /*@Bean
    @LoadBalanced // enables Eureka service name resolution
    public RestClient loadBalancedRestClient(RestClient.Builder builder) {
        RestClient loadBalancedRestClient = builder.build();
        return loadBalancedRestClient;
    }*/

    @Bean
    @LoadBalanced // enables Eureka service name resolution
    public RestTemplate loadBalancedRestTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
