package com.fitness.config;

import com.fitness.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/api/device/upload").permitAll()
                .requestMatchers("/api/collect-templates/**").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers("/api/ai/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers("/api/data/collect").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers("/api/data/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers("/api/device/**").hasRole("ADMIN")
                .requestMatchers("/api/export/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/test-items/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers("/api/test-items/**").hasRole("ADMIN")
                .requestMatchers("/api/user/profile/**").hasAnyRole("STUDENT", "TEACHER", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/students").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/student-profile").hasAnyRole("TEACHER", "ADMIN")
                .requestMatchers("/api/user/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
