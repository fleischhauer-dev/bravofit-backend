package de.fherfurt.bravofit.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfiguration class for Spring web security
 *
 * @author @ja6235fl
 */
@EnableWebSecurity
@Configuration
public class SecurityConfiguration {
    /**
     * Configures the security filter chain for the Spring application
     *
     * @param http HttpSecurity object to configure security settings
     * @return configured SecurityFilterChain
     * @throws Exception If an exception is thrown during configuration
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors().disable()
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).disable()
                .headers().disable();

        http
                .authorizeHttpRequests().requestMatchers(HttpMethod.POST, "/users/login", "/users/signup").anonymous()
                .and()
                .authorizeHttpRequests().requestMatchers("/docs", "/swag", "/api-docs/**", "/swagger-ui/**", "/error/**", "/").permitAll()
                .and()
                .authorizeHttpRequests().anyRequest().authenticated()
                .and()
                .httpBasic();

        return http.build();
    }
}
