package ir.piana.cloud.financial.micro.authorizationserver.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.oauth2.server.servlet.OAuth2AuthorizationServerProperties;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
public class AuthorizationServerConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
            throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                OAuth2AuthorizationServerConfigurer.authorizationServer();
        /*authorizationServerConfigurer.deviceAuthorizationEndpoint(Customizer.withDefaults())
                .deviceVerificationEndpoint(Customizer.withDefaults())
                .oidc(Customizer.withDefaults());*/

        http.securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                .with(authorizationServerConfigurer, authorizationServer ->
                                authorizationServer.deviceAuthorizationEndpoint(Customizer.withDefaults())
                                        .deviceVerificationEndpoint(Customizer.withDefaults())
                                        .oidc(Customizer.withDefaults())
                                /*authorizationServer
                                        .oidc(Customizer.withDefaults())*/
                                /*.oidc(oidc -> {
                                    oidc
                                            .providerConfigurationEndpoint(providerConfiguration -> providerConfiguration
                                                    .providerConfigurationCustomizer(customizer ->
                                                            customizer.jwkSetUrl("/.well-known/jwks.json")
                                                    )
                                            );
                                })*/   // Enable OpenID Connect 1.0
                )
                .authorizeHttpRequests((authorize) ->
                        authorize
                                .requestMatchers("/oauth2/authorize").permitAll()
                                .requestMatchers("/oauth2/device_authorization").permitAll()
                                .requestMatchers("/oauth2/token").permitAll()
                                /*.requestMatchers("/.well-known/jwks.json").permitAll()
                                .requestMatchers("/oauth2/jwks.json").permitAll()
                                .requestMatchers("/.well-known/openid-configuration").permitAll()
                                .requestMatchers("/oauth2/openid-configuration").permitAll()*/
                                .anyRequest().authenticated()
                )
                .sessionManagement(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository(
            OAuth2AuthorizationServerProperties properties,
            PasswordEncoder passwordEncoder) {
        List<RegisteredClient> allClients = new ArrayList<>();

        // 1. Load authorization_code from application.yml
        Map<String, OAuth2AuthorizationServerProperties.Client> yamlClients = properties.getClient();
        if (yamlClients != null) {
            allClients.addAll(
                    yamlClients.values().stream()
                            .map(c -> this.mapToRegisteredClient(c, passwordEncoder))
                            .toList()
            );
        }

        // 2. Add client credentials
        RegisteredClient credentialsClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("test-client")
                .clientSecret(passwordEncoder.encode("test-secret"))
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("read")
                .scope("write")
                .scope("openid")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .tokenSettings(TokenSettings.builder()
                        .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                        .idTokenSignatureAlgorithm(SignatureAlgorithm.RS256)
                        .accessTokenTimeToLive(Duration.ofSeconds(60 * 60))
                        .refreshTokenTimeToLive(Duration.ofSeconds(60 * 60))
                        .reuseRefreshTokens(true)
                        .build())
                .build();
        allClients.add(credentialsClient);

        // 3. Add device code
        RegisteredClient deviceCodeClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("device-client")
                .clientSecret(passwordEncoder.encode("secret"))
                .authorizationGrantType(AuthorizationGrantType.DEVICE_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .tokenSettings(TokenSettings.builder()
                        .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                        .idTokenSignatureAlgorithm(SignatureAlgorithm.RS256)
                        .accessTokenTimeToLive(Duration.ofSeconds(60 * 60))
                        .refreshTokenTimeToLive(Duration.ofSeconds(60 * 60))
                        .reuseRefreshTokens(true)
                        .build())
                .build();
        allClients.add(deviceCodeClient);

        // 3. Store all in memory
        return new InMemoryRegisteredClientRepository(allClients);
    }

    private RegisteredClient mapToRegisteredClient(OAuth2AuthorizationServerProperties.Client client, PasswordEncoder passwordEncoder) {
        RegisteredClient.Builder builder = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(client.getRegistration().getClientId())
                .clientSecret(passwordEncoder.encode(client.getRegistration().getClientSecret()));

        // grant types
        client.getRegistration().getAuthorizationGrantTypes()
                .forEach(grant -> builder.authorizationGrantType(new AuthorizationGrantType(grant)));

        // redirect URIs
        client.getRegistration().getRedirectUris()
                .forEach(builder::redirectUri);

        // scopes
        client.getRegistration().getScopes()
                .forEach(builder::scope);

        return builder.build();
    }
}