package com.academia.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/funcionarios").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/funcionarios/{id}").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/funcionarios/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/funcionarios").permitAll()
                )
                .httpBasic(Customizer.withDefaults()) // Define como o usuario prova quem é
                .csrf(csrf -> csrf.disable())
                .build();
    }

}