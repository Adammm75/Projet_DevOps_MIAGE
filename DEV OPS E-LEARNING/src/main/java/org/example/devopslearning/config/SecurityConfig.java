package org.example.devopslearning.config;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Protection CSRF active : Thymeleaf ajoute le jeton aux formulaires th:action,
                // et static/js/app.js l'ajoute aux requêtes fetch() et aux formulaires générés en JS.
                .csrf(csrf -> { })

                .authenticationProvider(authProvider())

                .authorizeHttpRequests(auth -> auth
                        // Pages et ressources publiques
                        .requestMatchers("/", "/login", "/register", "/error",
                                "/css/**", "/js/**", "/img/**", "/vendor/**", "/favicon.svg").permitAll()

                        // Espaces par rôle
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/teacher/**").hasRole("TEACHER")
                        .requestMatchers("/student/**").hasRole("STUDENT")
                        .requestMatchers("/progression/student/**").hasRole("STUDENT")
                        .requestMatchers("/progression/teacher/**").hasRole("TEACHER")
                        .requestMatchers("/badges/student/**").hasRole("STUDENT")
                        .requestMatchers("/badges/teacher/**").hasRole("TEACHER")

                        // API : les opérations pédagogiques sensibles sont réservées au personnel
                        .requestMatchers("/api/v1/audio/**", "/api/v1/gladia/**", "/api/resources/**",
                                "/api/inactivity/**").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/resources/search").authenticated()
                        .requestMatchers("/api/v1/resources/**").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers("/api/badges/course/**").hasAnyRole("TEACHER", "ADMIN")

                        // Tout le reste nécessite une authentification
                        .anyRequest().authenticated()
                )

                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}
