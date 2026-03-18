package com.capus.edu.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    @Lazy
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // ══════════════════════════════════════════════════════════
                        // PUBLIC ENDPOINTS (No Authentication Required)
                        // ══════════════════════════════════════════════════════════
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/u/login").permitAll()
                        .requestMatchers("/files/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()

                        // ══════════════════════════════════════════════════════════
                        // ⚠️ SPECIFIC RULES MUST COME BEFORE GENERAL RULES ⚠️
                        // ══════════════════════════════════════════════════════════

                        // ── MIXED ACCESS (Students/Admin/HOD can access) ──────────
                        .requestMatchers(HttpMethod.GET, "/faculty/faculties")
                        .hasAnyAuthority("ROLE_STUDENT", "ROLE_ADMIN", "ROLE_HOD")
                        .requestMatchers(HttpMethod.GET,"/student/notices")
                        .hasAnyAuthority("ROLE_STUDENT", "ROLE_HOD")
                        // ── FACULTY ENDPOINTS (Only FACULTY role) ─────────────────
                        .requestMatchers("/faculty/**").hasAuthority("ROLE_FACULTY")

                        // ── HOD ENDPOINTS ─────────────────────────────────────────
                        .requestMatchers("/hod/**").hasAuthority("ROLE_HOD")

                        // ── ADMIN ENDPOINTS ───────────────────────────────────────
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")

                        // ── STUDENT CREATION (Admin/HOD only) ────────────────────
                        .requestMatchers("/u/create-student")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_HOD")

                        // ── STUDENT ENDPOINTS ─────────────────────────────────────
                        .requestMatchers("/student/**").hasAuthority("ROLE_STUDENT")


                        // ── ALL OTHER REQUESTS (Must be authenticated) ────────────
                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}