package ir.piana.cloud.financial.micro.usermanagement.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**", "/login").permitAll()
                        .anyRequest().authenticated()
                )
                /*.formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/home", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )*/
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                );
        ;
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(RestTemplate loadBalancedRestTemplate) {
        // The issuer URI with Eureka service name
        String issuerUri = "http://localhost:8000/micro-authorization-server";
//        String issuerUri = "http://micro-gateway/micro-authorization-server";

        // First, fetch OIDC metadata manually with WebClient (LoadBalanced)
        ResponseEntity<OidcIssuerMetadata> forEntity = loadBalancedRestTemplate
                .getForEntity(issuerUri + "/.well-known/openid-configuration", OidcIssuerMetadata.class);


        // Create NimbusJwtDecoder with jwks_uri from metadata
        return NimbusJwtDecoder.withJwkSetUri(forEntity.getBody().getJwksUri()).build();
    }

    @Data
    public static class OidcIssuerMetadata {
        @JsonProperty("jwks_uri")
        private String jwksUri;
    }

}
