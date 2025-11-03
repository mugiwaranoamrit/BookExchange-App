package com.bookexchange.book.config;

import com.bookexchange.book.security.KeycloakRealmRoleConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // allow CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public media (book covers) + public browse/read
                        .requestMatchers(HttpMethod.GET, "/media/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/books/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/internal/**").permitAll()

                        // Auth required
                        .requestMatchers(HttpMethod.POST, "/books/ocr").authenticated()
                        .requestMatchers(HttpMethod.POST, "/books").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/books/*").hasAnyRole("USER","ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/books/*").hasAnyRole("USER","ADMIN")

                        // IMPORTANT: controller uses PUT for cover upload
                        .requestMatchers(HttpMethod.PUT, "/books/*/cover").hasAnyRole("USER", "ADMIN")

                        // (Optional safety: if any old client still uses POST for cover)
                        .requestMatchers(HttpMethod.POST, "/books/*/cover").hasAnyRole("USER", "ADMIN")

                        // everything else
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtAuthConverter()))
                );

        return http.build();
    }

    @Bean
    Converter<Jwt, ? extends AbstractAuthenticationToken> keycloakJwtAuthConverter() {
        // keep OAuth2 scopes if present
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        scopes.setAuthorityPrefix("SCOPE_");
        scopes.setAuthoritiesClaimName("scope");

        KeycloakRealmRoleConverter realm = new KeycloakRealmRoleConverter();

        return jwt -> {
            Collection<GrantedAuthority> auths = new ArrayList<>();
            auths.addAll(scopes.convert(jwt));
            auths.addAll(realm.convert(jwt)); // maps realm roles to ROLE_*
            String principal = jwt.getClaimAsString("preferred_username");
            return new JwtAuthenticationToken(jwt, auths, principal);
        };
    }

   /* @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("http://localhost:5173"));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization","Content-Type","X-Requested-With","Cache-Control"));
        cfg.setExposedHeaders(List.of("Authorization","Location"));
        cfg.setAllowCredentials(true);
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }*/
}
