package com.dallman.lookingtoplay.security;

import com.dallman.lookingtoplay.repository.UserRepository;
import com.dallman.lookingtoplay.user.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

/** Adapts persisted account data to the framework's authentication contract. */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final Logger logger = Logger.getLogger(getClass().getName());

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(UserRepository userRepository,  PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Resolves a sign-in name and exposes its stored permissions to the security framework. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User appUser = userRepository.findByUsername(username);
        if (appUser == null) {
            logger.info("No user found with username: " + username);
            throw new UsernameNotFoundException("user not found: " + username);
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(appUser.getUsername())
                .password(appUser.getPassword())
                .authorities(appUser.getAuthorities().stream()
                        .map(authority -> new SimpleGrantedAuthority(authority.getAuthority()))
                        .toList())
                .build();
    }

    /** Produces the same authentication view for code that starts with a local account key. */
    public UserDetails loadUserById(int id) throws UsernameNotFoundException {
        User appUser = userRepository.findById(id);
        if (appUser == null) {
            logger.info("No user found with id: " + id);
            throw new UsernameNotFoundException("user not found: " + id);
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(appUser.getUsername())
                .password(appUser.getPassword())
                .authorities(appUser.getAuthorities().stream()
                        .map(authority -> new SimpleGrantedAuthority(authority.getAuthority()))
                        .toList())
                .build();
    }
}
