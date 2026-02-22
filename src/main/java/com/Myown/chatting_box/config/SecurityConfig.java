package com.Myown.chatting_box.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
        	.cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth

            	    // Static files
            	    .requestMatchers("/uploads/**").permitAll()
            	    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            	    // Auth APIs
            	    .requestMatchers("/api/auth/**").permitAll()

            	    // 🔥 WebSocket handshake (FIXED)
            	    .requestMatchers("/chat/**").permitAll()
            	    .requestMatchers("/ws/**").permitAll()

            	    // Protected APIs
            	    .requestMatchers("/api/profile/**").authenticated()
            	    .requestMatchers("/api/users/**").authenticated()
            	    .requestMatchers("/api/messages/**").authenticated()
            	    .requestMatchers("/api/groups/**").authenticated()
            	    .requestMatchers("/api/account/**").authenticated()
            	    .requestMatchers("/api/block/**").authenticated()
            	    .requestMatchers("/api/status").authenticated()

            	    .anyRequest().authenticated()
            	);

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // ⚠ For development (Ngrok / Expo)
        configuration.setAllowedOriginPatterns(List.of("*"));

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}


