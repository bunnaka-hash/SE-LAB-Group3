package edu.itc.shop.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Who may call what.
 *
 * <ul>
 *   <li>The API is stateless: no session and no login page, every request brings its own JWT.
 *       CSRF protection is switched off because there is no session cookie to protect.</li>
 *   <li>{@code POST} and {@code PATCH} under {@code /api/**} need the role ADMIN: 403 for other users.</li>
 *   <li>Everything else under {@code /api/**} needs a valid JWT: 401 without one.</li>
 *   <li>All other URLs are public, for example the product page {@code /products/{sku}}.</li>
 * </ul>
 *
 * <p>The 401 and 403 answers are problem details, written by {@link JwtFilter}.
 */
@Configuration
@EnableWebSecurity
@Import(JwtFilter.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, ex) ->
                                jwtFilter.reject(response, HttpStatus.UNAUTHORIZED, "A bearer token is required"))
                        .accessDeniedHandler((request, response, ex) ->
                                jwtFilter.reject(response, HttpStatus.FORBIDDEN, "The role ADMIN is required")))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * Spring Boot would also register every filter bean with the web server, so the filter would run twice.
     * The JWT filter belongs to the security chain only.
     */
    @Bean
    FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {
        FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(jwtFilter);
        registration.setEnabled(false);
        return registration;
    }
}
