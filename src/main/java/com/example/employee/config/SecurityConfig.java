
package com.example.employee.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_READER = "READER";
    private static final int MIN_PASSWORD_LENGTH = 12;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(
            @Value("${app.reader-password}") String readerPassword,
            @Value("${app.admin-password}") String adminPassword,
            PasswordEncoder passwordEncoder) {

        validatePassword(readerPassword);
        validatePassword(adminPassword);

        UserDetails reader = User.withUsername("reader")
                .password(passwordEncoder.encode(readerPassword))
                .roles(ROLE_READER)
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode(adminPassword))
                .roles(ROLE_ADMIN)
                .build();

        return new InMemoryUserDetailsManager(reader, admin);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain filter(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider)
            throws Exception {

        http
                .authenticationProvider(authenticationProvider)
                .csrf().disable()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers(
                        "/actuator/health",
                        "/actuator/health/**"
                ).permitAll()

                .antMatchers(
                        HttpMethod.GET,
                        "/employees",
                        "/employees/**"
                ).hasAnyRole(ROLE_READER, ROLE_ADMIN)

                .antMatchers(
                        "/employees",
                        "/employees/**"
                ).hasRole(ROLE_ADMIN)

                .antMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**"
                ).hasRole(ROLE_ADMIN)

                .anyRequest().denyAll()
                .and()
                .httpBasic();

        return http.build();
    }

    private void validatePassword(String password) {
        if (password == null ||
                password.length() < MIN_PASSWORD_LENGTH) {

            throw new IllegalArgumentException(
                    "Passwords must contain at least 12 characters"
            );
        }
    }
}

