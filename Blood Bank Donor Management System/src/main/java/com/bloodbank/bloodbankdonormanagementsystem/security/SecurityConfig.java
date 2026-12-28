package com.bloodbank.bloodbankdonormanagementsystem.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) ->
                                writeProblemJson(res, HttpStatus.UNAUTHORIZED, "Unauthorized",
                                        "Authentication is required to access this resource"))
                        .accessDeniedHandler((req, res, accessEx) ->
                                writeProblemJson(res, HttpStatus.FORBIDDEN, "Forbidden",
                                        "You do not have permission to access this resource")))
                .authorizeHttpRequests(auth -> auth
                        // Fix #5: Explicit public auth endpoints only (not wildcard /api/v1/auth/**)
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout").permitAll()
                        // Fix #6 (Modified): Kept open for dev/demo review; gate with @Profile("!prod") in production
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()

                        // Units & Issuances
                        .requestMatchers(HttpMethod.GET, "/api/v1/units/**").hasAnyRole("ADMIN", "STAFF", "HOSPITAL")
                        .requestMatchers("/api/v1/issuances/**").hasAnyRole("ADMIN", "STAFF")

                        // Fix #2: Explicit HTTP methods for Blood Requests
                        .requestMatchers(HttpMethod.POST, "/api/v1/requests/**").hasAnyRole("HOSPITAL", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/requests/**").hasAnyRole("HOSPITAL", "STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/requests/**").hasAnyRole("STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/requests/**").hasAnyRole("HOSPITAL", "ADMIN")

                        // Fix #3: Explicit HTTP methods for Donors (paired with OwnershipGuard)
                        .requestMatchers(HttpMethod.GET, "/api/v1/donors/**").hasAnyRole("DONOR", "STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/donors/**").hasAnyRole("DONOR", "STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/donors/**").hasAnyRole("DONOR", "STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/donors/**").hasAnyRole("STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/donors/**").hasAnyRole("STAFF", "ADMIN")

                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private void writeProblemJson(
            HttpServletResponse response,
            HttpStatus status,
            String title,
            String detail) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write("""
                {"type":"about:blank","title":"%s","status":%d,"detail":"%s"}
                """.formatted(title, status.value(), detail));
    }
}