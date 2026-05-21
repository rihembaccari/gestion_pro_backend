package com.clinisys.gestionpro.config;

import com.clinisys.gestionpro.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity   // ← enables @PreAuthorize on controllers
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtils, userDetailsService);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // ── Preflight (OPTIONS) — always allow ────────────────
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ── Public ────────────────────────────────────────────
                        .requestMatchers("/api/auth/login").permitAll()

                        // ── User management ───────────────────────────────────
                        .requestMatchers(HttpMethod.POST,   "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/utilisateurs/**").authenticated()

                        // ── Projects ──────────────────────────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/projets/**").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/projets/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.PUT,    "/api/projets/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.DELETE, "/api/projets/**").hasAnyRole("ADMIN", "CHEF_PROJET")

                        // ── Reference data ────────────────────────────────────
                        .requestMatchers("/api/regions/**").authenticated()
                        .requestMatchers("/api/statuts/**").authenticated()

                        // ── Processus ─────────────────────────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/processus/**").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/processus/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.PUT,    "/api/processus/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.DELETE, "/api/processus/**").hasAnyRole("ADMIN", "CHEF_PROJET")

                        // ── Taches ────────────────────────────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/taches/**").authenticated()
                        .requestMatchers(HttpMethod.POST,   "/api/taches/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.PUT,    "/api/taches/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.PATCH,  "/api/taches/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers(HttpMethod.DELETE, "/api/taches/**").hasAnyRole("ADMIN", "CHEF_PROJET")

                        // ── AI Task Generation ─────────────────────────────
                        .requestMatchers("/api/projets/*/ai/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers("/api/ai/taches/**").hasAnyRole("ADMIN", "CHEF_PROJET")

                        .requestMatchers("/api/projets/*/ai/risques/**").hasAnyRole("ADMIN", "CHEF_PROJET")
                        .requestMatchers("/api/ai/risques/**").hasAnyRole("ADMIN", "CHEF_PROJET")

                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 401 when token missing/invalid, 403 when role insufficient
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.setStatus(401);
                            response.getWriter().write(
                                    "{\"error\":\"Missing or invalid token — please log in\"}"
                            );
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.setStatus(403);
                            response.getWriter().write(
                                    "{\"error\":\"Access denied — insufficient permissions\"}"
                            );
                        })
                )
                .addFilterBefore(
                        jwtAuthenticationFilter(),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}