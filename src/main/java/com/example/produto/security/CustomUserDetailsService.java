package com.example.produto.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // For simplicity, we're creating a hardcoded user
        // In a real application, this would come from a database
        if ("user".equals(username)) {
            return new User("user", "$2a$10$EblcYrp7J5oJlBEhSDmzIu3y6H.6W29W4j.n.1.hn.3p5v6q7r8s9", new ArrayList<>());
        } else {
            throw new UsernameNotFoundException("User not found: " + username);
        }
    }
}