package search.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // Swagger / OpenAPI
                        .pathMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/webjars/**").permitAll()
                        // Actuator Health Checks
                        .pathMatchers("/actuator/health/**").permitAll()
                        // Endpoints personalizados exigem token válido (USER, EDITOR ou ADMIN)
                        .pathMatchers(HttpMethod.GET, "/api/v1/search/recommendations/**").hasAnyRole("USER", "EDITOR", "ADMIN")
                        // Leitura pública de busca, filtros, autocomplete e trending
                        .pathMatchers(HttpMethod.GET, "/api/v1/search/**").permitAll()
                        // Endpoints administrativos técnicos (ex: cache evict / reindex)
                        .pathMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "EDITOR")
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(reactiveJwtAuthenticationConverter()))
                )
                .build();
    }

    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> reactiveJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<String> roles = new HashSet<>();

        // 1. Claim "scope" usada pelo auth-user-service (ex: "ADMIN" ou "ADMIN EDITOR")
        Object scopeClaim = jwt.getClaim("scope");
        if (scopeClaim instanceof String scopeStr && !scopeStr.isBlank()) {
            roles.addAll(Arrays.asList(scopeStr.trim().split("\\s+")));
        } else if (scopeClaim instanceof Collection<?> scopeList) {
            scopeList.forEach(r -> roles.add(String.valueOf(r)));
        }

        // 2. Claim direta "roles": ["ADMIN", "EDITOR"]
        List<String> directRoles = jwt.getClaimAsStringList("roles");
        if (directRoles != null) {
            roles.addAll(directRoles);
        }

        // 3. Claim padrão Keycloak "realm_access.roles"
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> realmRoles) {
            realmRoles.forEach(r -> roles.add(String.valueOf(r)));
        }

        return roles.stream()
                .map(String::trim)
                .filter(r -> !r.isEmpty())
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase(Locale.ROOT))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toUnmodifiableSet());
    }
}
