package com.elvolcan.backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.elvolcan.backend.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exception -> exception.authenticationEntryPoint((request, response, authException) ->
                response.sendError(401, "Unauthorized")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-dark.css")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/*", "/api/v1/productos", "/api/v1/productos/*")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/clientes", "/api/v1/clientes")
                        .permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/clientes/*", "/api/v1/clientes/*")
                        .hasAnyRole("ADMIN", "CLIENTE")
                        .requestMatchers(HttpMethod.POST, "/api/pedidos", "/api/v1/pedidos")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos", "/api/v1/productos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/*", "/api/v1/productos/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/*", "/api/v1/productos/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/clientes/actual").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/clientes", "/api/clientes/*", "/api/v1/clientes", "/api/v1/clientes/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/clientes/*", "/api/v1/clientes/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pedidos", "/api/pedidos/*", "/api/v1/pedidos", "/api/v1/pedidos/*").hasAnyRole("ADMIN", "CLIENTE")
                        .requestMatchers(HttpMethod.PUT, "/api/pedidos/*", "/api/v1/pedidos/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/pedidos/*", "/api/v1/pedidos/*").hasRole("ADMIN")
                        .anyRequest()
                        .authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    UserDetailsService userDetailsService(SecurityProperties securityProperties, PasswordEncoder passwordEncoder) {
        UserDetails user = User.withUsername(securityProperties.getUser().getUsername())
                .password(passwordEncoder.encode(securityProperties.getUser().getPassword()))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
