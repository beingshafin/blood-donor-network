package com.blooddonor.config;

import com.blooddonor.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/** Form login + role-based URL rules. */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, UserRepository users) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register/**", "/css/**", "/error", "/favicon.ico").permitAll()
                .requestMatchers("/donor/**").hasRole("DONOR")
                .requestMatchers("/hospital/**").hasRole("HOSPITAL")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(dashboardRedirect(users)) // polymorphism: getDashboardUrl()
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/").permitAll());
        return http.build();
    }

    /** After login, send each user to their own dashboard (overridden per subclass). */
    private AuthenticationSuccessHandler dashboardRedirect(UserRepository users) {
        return (HttpServletRequest req, HttpServletResponse res, Authentication auth) -> {
            String url = users.findByEmail(auth.getName())
                    .map(user -> user.getDashboardUrl()) // Donor/Hospital/Admin override this
                    .orElse("/");
            res.sendRedirect(url);
        };
    }
}
