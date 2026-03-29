package com.clinisys.gestionpro.config;

import com.clinisys.gestionpro.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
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

                        // Public — login only (register is removed from public)
                        .requestMatchers("/api/auth/login").permitAll()

                        // User management — ADMIN only
                        .requestMatchers(HttpMethod.POST,   "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/utilisateurs/**").authenticated()

                        // Projects — authenticated (service layer enforces role rules)
                        .requestMatchers("/api/projets/**").authenticated()

                        // Reference data — authenticated
                        .requestMatchers("/api/regions/**").authenticated()
                        .requestMatchers("/api/statuts/**").authenticated()

                                // Charters — both roles can read and save
                                .requestMatchers(HttpMethod.GET,    "/api/charters/**").authenticated()
                                .requestMatchers(HttpMethod.POST,   "/api/charters/**").authenticated()
// Only admin can delete
                                .requestMatchers(HttpMethod.DELETE, "/api/charters/**").hasRole("ADMIN")

                        //processus
                                .requestMatchers(HttpMethod.GET,  "/api/projets/*/processus").authenticated()
                                .requestMatchers(HttpMethod.POST, "/api/projets/*/processus").hasAnyRole("ADMIN","CHEF_PROJET")
                                .requestMatchers(HttpMethod.PUT,  "/api/processus/**").hasAnyRole("ADMIN","CHEF_PROJET")
                                .requestMatchers(HttpMethod.DELETE,"/api/processus/**").hasAnyRole("ADMIN","CHEF_PROJET")


                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(
                        jwtAuthenticationFilter(),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}