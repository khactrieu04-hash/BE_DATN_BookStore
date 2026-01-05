package com.devsoga.BookStore_V2.configurations;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

import com.devsoga.BookStore_V2.services.UserDetailServiceCustomizer;

import com.devsoga.BookStore_V2.services.UserDetailServiceCustomizer;


@Configuration
public class SecurityConfig {

    private static final String[] WHITE_LIST = {
        "/v1/api/products/**",
        "/v1/api/auth/**",
        "/v1/api/account/register",
        "/v1/api/categories/**",
        "/v1/api/comments/**",
        "/uploads/**",
        "/v1/api/reviews/**",
        "/v1/api/reviews/product/**",     
        "/v1/api/reviews/can-review/**",  
        "/v1/api/orders/**",
        "/ws/**" ,
        "/v1/api/qa/**",                 
        "/v1/api/vnpay/**",
        // "/v1/api/account/update/**"
    };

    @Autowired
    private UserDetailServiceCustomizer userDetailsService;

    @Autowired
    private JwtDecoderConfig jwtDecoderConfig;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(request -> {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOriginPatterns(List.of("*"));
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true);
                return config;
            }))
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(WHITE_LIST).permitAll()

                // Các request còn lại (ví dụ POST /v1/api/reviews) vẫn yêu cầu auth
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(t -> t.decoder(jwtDecoderConfig))
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authenticationProvider =
                new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());

        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

