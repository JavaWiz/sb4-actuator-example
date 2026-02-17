package com.javawiz.config;

import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /*
     * This configuration secures the Actuator endpoints.
     * The /actuator/health endpoint is accessible to everyone,
     * while all other Actuator endpoints require the user to have the ADMIN role.
     * Additionally, any other request to the application must be authenticated.
     * HTTP Basic authentication is used for simplicity, and a custom realm name "Actuator Realm" is set for better identification in client applications.
     * Instead of matching raw paths, use Spring Boot’s built-in actuator matcher.
     * This is cleaner and future-proof. Works even if actuator base path changes.
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //Disable CSRF for Actuator endpoints so POST works
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(EndpointRequest.toAnyEndpoint())
                ).authorizeHttpRequests(auth -> auth
                        .requestMatchers("/dashboard/**").permitAll()   // allow dashboard
                        .requestMatchers(EndpointRequest.to("health")).permitAll()
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).hasRole("ADMIN")
                        .anyRequest().authenticated()
                ).httpBasic( httpSecurityHttpBasicConfigurer ->
                        httpSecurityHttpBasicConfigurer.realmName("Actuator Realm"));

        return http.build();
    }
}