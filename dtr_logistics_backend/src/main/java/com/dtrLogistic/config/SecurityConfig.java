package com.dtrLogistic.config;

import com.dtrLogistic.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
@Configuration
@EnableMethodSecurity
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter
            jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration
                .getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                            "/api/auth/**"
                    ).permitAll()
                    .requestMatchers("/api/payments/refund-webhook").permitAll()
                    .requestMatchers(
                            "/api/admin/**"
                    ).hasRole("ADMIN")
                     .requestMatchers("/api/admin/drivers/**").hasRole("ADMIN")
                     .requestMatchers("/api/admin/payments/**").hasRole("ADMIN")
                     .requestMatchers("/api/driver/**").hasRole("DRIVER")
                    .requestMatchers(
                            "/api/customer/**"
                    ).hasRole("CUSTOMER")
                    .requestMatchers("/api/customer/tracking/**").hasRole("CUSTOMER")
                    .requestMatchers("/api/driver/tracking/**").hasRole("DRIVER")
                    .requestMatchers("/api/admin/refunds/**").hasRole("ADMIN")
                    .requestMatchers("/api/customer/shipments/**").authenticated()
                    .requestMatchers("/api/admin/shipments/**").hasRole("ADMIN")
                    .requestMatchers("/api/notifications/preferences/**")
.hasAnyRole("CUSTOMER", "ADMIN", "SUPER_ADMIN", "DRIVER")
                    .requestMatchers("/api/customer/tracking/**").hasRole("CUSTOMER")
                    .anyRequest()
                    .authenticated()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}