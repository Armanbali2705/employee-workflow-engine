
package com.example.employee_workflow_engine.config;

import com.example.employee_workflow_engine.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/login").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/users/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.POST, "/api/users")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.PUT, "/api/users/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.PATCH, "/api/users/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.DELETE, "/api/users/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/workflow-templates/**")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/workflow-templates")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.PATCH, "/api/workflow-templates/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.DELETE, "/api/workflow-templates/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/workflow-executions/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER")

                        .requestMatchers(HttpMethod.POST, "/api/workflow-executions")
                        .hasAnyRole("ADMIN", "HR", "MANAGER")

                        .requestMatchers(HttpMethod.PATCH, "/api/workflow-executions/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/admin/automation/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                org.springframework.http.HttpMethod.PATCH,
                                "/api/workflow-executions/*/cancel"
                        ).hasAnyRole("ADMIN", "HR", "MANAGER")

                        .requestMatchers(
                                org.springframework.http.HttpMethod.GET,
                                "/api/workflow-executions/*/history"
                        ).hasAnyRole("ADMIN", "HR", "MANAGER")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                        )
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        response.sendError(HttpStatus.FORBIDDEN.value())
                        )
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
