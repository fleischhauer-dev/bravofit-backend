package de.fherfurt.bravofit.api.config;

import de.fherfurt.bravofit.storage.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * UserDetailsService class for Spring web security authentication
 *
 * @author @ja6235fl
 */
@Service
public class UserDetailService implements UserDetailsService {
    private final UserRepository userRepository;

    public UserDetailService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates AuthenticationManager for the Spring application
     *
     * @param http              HttpSecurity object
     * @param userDetailService UserDetailService to load user details for authentication
     * @return configured AuthenticationManager
     * @throws Exception If an exception is thrown during configuration
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http, UserDetailService userDetailService)
            throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailService)
                .and()
                .build();
    }

    /**
     * Loads user details by username for authentication
     *
     * @param username username to load user details
     * @return UserDetails object representing user
     * @throws UsernameNotFoundException If user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        de.fherfurt.bravofit.storage.entities.User user = userRepository.findByEmail(username);

        if (user == null)
            throw new UsernameNotFoundException("Invalid username or password.");

        return new User(
                user.getEmail(),
                "{noop}" + user.getPassword(),
                new ArrayList<>()
        );
    }
}
