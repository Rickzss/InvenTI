package com.inventi.inventidemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a.anyRequest().permitAll())
                .csrf(Customizer.withDefaults())
                .formLogin(f -> f.disable())
                .httpBasic(b -> b.disable())
                .logout(l -> l.disable())
                // Token ausente ou inválido (inclusive sessão expirada): volta para o login
                .exceptionHandling(e -> e.accessDeniedHandler(
                        (request, response, ex) -> response.sendRedirect(request.getContextPath() + "/login")));
        return http.build();
    }

    @Bean
    UserDetailsService semUsuariosEmMemoria() {
        return new InMemoryUserDetailsManager();
    }
}