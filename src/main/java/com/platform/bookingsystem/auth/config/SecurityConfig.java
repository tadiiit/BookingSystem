
package com.platform.bookingsystem.auth.config;

import com.platform.bookingsystem.auth.security.JwtAuthenticationFilter;
import com.platform.bookingsystem.auth.service.CustomDetailsService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.platform.bookingsystem.auth.entity.Role.*;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomDetailsService customDetailsService;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            CustomDetailsService customDetailsService
    ) {
        this.jwtFilter = jwtFilter;
        this.customDetailsService = customDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(authenticationProvider())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.GET, "/").permitAll()

                        // Authentication endpoints
                      //  Store admin authentication endpoint
                        .requestMatchers(
                                        "/api/auth/store-admin/register",
                                        "/api/auth/store-admin/login"
                                ).permitAll()

                             // Email verification and password reset
                        .requestMatchers(
                                        "/api/auth/verify-email",
                                        "/api/auth/resend-verification",
                                        "/api/auth/forgot-password",
                                        "/api/auth/reset-password"
                                ).permitAll()

                        // Authenticated profile and password change
                        .requestMatchers(
                                "/api/auth/store-admin/me",
                                "/api/auth/change-password"
                        ).authenticated()

                        // Public website APIs
                        .requestMatchers("/api/public/**").permitAll()

                        // Normal/customer APIs - no login required
                        .requestMatchers("/api/customer/**").permitAll()


                        // Admin APIs - ADMIN role required
                        .requestMatchers("/api/admin/**")
                        .hasAnyRole("ADMIN", "STORE_ADMIN", "STORE_EMPLOYEE")



                        .requestMatchers("/api/platform-admin/**")
                        .hasAnyRole("PLATFORM_ADMIN" , "ADMIN")

                        //website
                        .requestMatchers("/api/websites")
                        .hasAnyRole("PLATFORM_ADMIN", "STORE_ADMIN")

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Prevent duplicate servlet registration of JWT filter
    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter
    ) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }
}
