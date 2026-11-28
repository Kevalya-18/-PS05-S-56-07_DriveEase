package com.driveease.management.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .logout(logout -> logout.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                /*
                 * CUSTOMER SUPPORT
                 *
                 * Customer can create a support request
                 * and view their own requests.
                 */
                .requestMatchers(
                    HttpMethod.POST,
                    "/management/support"
                )
                .hasRole("CUSTOMER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/management/support/my"
                )
                .hasRole("CUSTOMER")

                /*
                 * STAFF + ADMIN
                 *
                 * Staff handles customer-care requests.
                 */
                .requestMatchers(
                    HttpMethod.GET,
                    "/management/support"
                )
                .hasAnyRole("STAFF", "ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/management/support/**"
                )
                .hasAnyRole("STAFF", "ADMIN")

                /*
                 * Other management APIs remain ADMIN only.
                 */
                .requestMatchers("/management/**")
                .hasRole("ADMIN")

                /*
                 * Everything else requires authentication.
                 */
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