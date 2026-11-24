package com.project.eventra.config;

import com.project.eventra.filters.UserProvisioningFilters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity,
                                           UserProvisioningFilters userProvisioningFilters,
                                           KeycloakJwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {

        httpSecurity
                .authorizeHttpRequests(authorize -> authorize
                        // Let error responses through so clients see the real status instead of 401
                        .requestMatchers("/error").permitAll()
                        // Anyone can browse published events
                        .requestMatchers(HttpMethod.GET, "/api/v1/published-events/**").permitAll()
                        // Any logged-in user can buy tickets and see their own tickets
                        .requestMatchers(HttpMethod.POST, "/api/v1/events/*/ticket-types/*/tickets").authenticated()
                        .requestMatchers("/api/v1/tickets/**").authenticated()
                        // Organizers manage their events
                        .requestMatchers("/api/v1/events/**").hasRole("ORGANIZER")
                        // Staff validate tickets at the door
                        .requestMatchers("/api/v1/ticket-validations/**").hasRole("STAFF")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .addFilterAfter(userProvisioningFilters, BearerTokenAuthenticationFilter.class);

        return httpSecurity.build();
    }
}
