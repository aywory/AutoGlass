package ru.dontu.autoglass.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain web(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(registry -> registry
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                .requestMatchers("/catalog", "/catalog/**").hasRole("ADMIN")
                .anyRequest().permitAll())
            .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", true))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService accounts(PasswordEncoder encoder,
                                @Value("${app.admin-password}") String adminPassword,
                                @Value("${app.viewer-password}") String viewerPassword) {
        UserDetails admin = User.withUsername("admin").password(encoder.encode(adminPassword))
            .roles("ADMIN").build();
        UserDetails viewer = User.withUsername("viewer").password(encoder.encode(viewerPassword))
            .roles("VIEWER").build();
        return new InMemoryUserDetailsManager(admin, viewer);
    }
}
