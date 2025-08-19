package ir.piana.cloud.financial.micro.authorizationserver.config;

import ir.piana.cloud.financial.micro.authorizationserver.data.repository.UserRepository;
import ir.piana.cloud.financial.micro.authorizationserver.data.service.DatabaseUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/h2-console/**");
    }

    @Bean
    @Order(2) // make sure this runs after auth server filter chain
    public SecurityFilterChain defaultSecurityFilterChain(
            HttpSecurity http, UserDetailsService userDetailsService) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/user/**").hasAuthority("USER")
                        .anyRequest().authenticated()
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(Customizer.withDefaults())
                .userDetailsService(userDetailsService)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS) // default
//                                .invalidSessionUrl("/session-invalid") // redirect if session is invalid
//                                .invalidSessionUrl("/login?concurrent") // redirect if session is invalid
                                .maximumSessions(1) // allow only 1 concurrent session per user
                                .maxSessionsPreventsLogin(false) // if true, block new login when session limit reached
                                .expiredUrl("/login?expired")  // kicked out old session goes here
                                .expiredSessionStrategy(event -> {
                                    HttpServletResponse response = event.getResponse();
                                    response.sendRedirect("/login?concurrent");
                                })
                );
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository userRepository) {
        return new DatabaseUserDetailsService(userRepository);
    }

    /*@Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails userDetails = User
                .withUsername("user")
                .password(passwordEncoder.encode("pass"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(userDetails);
    }*/
}
