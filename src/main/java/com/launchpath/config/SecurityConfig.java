package com.launchpath.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.Assert;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${app.security.admin.username:launchpath-admin}") String username,
            @Value("${app.security.admin.password:local-dev-password-change-me}") String password,
            Environment environment) {

        Assert.hasText(username, "Admin username must be configured.");
        Assert.hasText(password, "Admin password must be configured.");

        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            Assert.isTrue(
                    !"local-dev-password-change-me".equals(password),
                    "The default development admin password cannot be used in production."
            );
        }

        UserDetails admin = User.withUsername(username)
                .password(encoder.encode(password))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public JwtAuthenticationConverter clerkJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(
                jwt -> List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter clerkJwtAuthenticationConverter,
            @Value("${app.security.clerk.enabled:false}") boolean clerkEnabled)
            throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/student/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/organizations/register").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/organizations/me",
                                "/api/v1/organizations/me/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/organizations/*/opportunities").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/opportunities",
                                "/api/v1/opportunities/**",
                                "/api/v1/organizations",
                                "/api/v1/organizations/*",
                                "/api/v1/organizations/*/opportunities").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/organizations").hasRole("ADMIN")
                        .requestMatchers(
                                "/api/v1/opportunities",
                                "/api/v1/opportunities/**",
                                "/api/v1/organizations",
                                "/api/v1/organizations/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults());

        if (clerkEnabled) {
            http.oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt.jwtAuthenticationConverter(
                            clerkJwtAuthenticationConverter)));
        }

        return http.build();
    }
}
