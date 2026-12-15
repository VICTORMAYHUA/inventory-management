package com.inventory.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Inicio de sesión con formulario y sesión HTTP. La protección CSRF queda activa:
 * Thymeleaf agrega el token automáticamente en cada formulario con th:action.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private static final String ADMINISTRATOR_ROLE = "ADMIN";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .authorizeHttpRequests(authorizationRegistry -> authorizationRegistry
                        .requestMatchers("/login", "/css/**", "/error").permitAll()
                        .requestMatchers("/categories/new", "/categories/*/edit",
                                "/products/new", "/products/*/edit").hasRole(ADMINISTRATOR_ROLE)
                        .requestMatchers(HttpMethod.POST, "/categories/**", "/products/**").hasRole(ADMINISTRATOR_ROLE)
                        .anyRequest().authenticated())
                .formLogin(formLoginConfigurer -> formLoginConfigurer
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logoutConfigurer -> logoutConfigurer
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(exceptionConfigurer -> exceptionConfigurer
                        .accessDeniedPage("/access-denied"))
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
