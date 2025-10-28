package com.example.medicine_marketplace.security;

import com.example.medicine_marketplace.entity.User;
import com.example.medicine_marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User.UserBuilder;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        com.example.medicine_marketplace.entity.User appUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        UserBuilder builder = org.springframework.security.core.userdetails.User.withUsername(appUser.getEmail());
        builder.password(appUser.getPassword());
        builder.roles("USER"); // basic role
        return builder.build();
    }
}
