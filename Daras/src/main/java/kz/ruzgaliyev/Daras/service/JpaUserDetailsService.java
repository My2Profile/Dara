package kz.ruzgaliyev.Daras.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import kz.ruzgaliyev.Daras.entity.User;
import kz.ruzgaliyev.Daras.repository.UserRepository;

@Service 
public class JpaUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final UserRepository userRepository;

    public JpaUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public org.springframework.security.core.userdetails.UserDetails loadUserByUsername(String username) throws org.springframework.security.core.userdetails.UsernameNotFoundException {
        User currentUser = userRepository.findByEmail(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        
        return org.springframework.security.core.userdetails.User.withUsername(currentUser.getEmail())
                .password(currentUser.getPassword())
                .roles(currentUser.getRole())
                .disabled(!currentUser.isActive())
                .build();
    }

    
    
}

