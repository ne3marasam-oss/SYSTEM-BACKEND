package com.sch.sasing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {}) 
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // السماح بالوصول الكامل لكل مسارات الـ API ومجلدات الرفع والمجلدات العامة
                .requestMatchers("/api/**", "/uploads/**", "/css/**", "/js/**", "/images/**").permitAll()
                .anyRequest().permitAll() // السماح لأي طلب آخر بالمرور لتجنب أي حظر
            )
            .formLogin(form -> form.disable()) 
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/api/auth/logout"))
                .logoutSuccessHandler((request, response, authentication) -> {
                    response.setStatus(200);
                })
                .permitAll()
            );

        return http.build();
    }
}