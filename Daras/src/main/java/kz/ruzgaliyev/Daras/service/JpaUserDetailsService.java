package kz.ruzgaliyev.Daras.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import kz.ruzgaliyev.Daras.entity.User;
import kz.ruzgaliyev.Daras.repository.UserRepository;

@Service 
public class JpaUserDetailsService {

    private final UserRepository userRepository;

    public JpaUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private User loadUserByUsername(String username) {
        User currentUser = userRepository.findByEmail(username)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with this email not found"));
        
        return org.springframework.security.core.userdetails.User.withUsername(currentUser.getEmail())
                .password(currentUser.getPassword())
                .roles(currentUser.getRole())
                .disabled(!currentUser.getActive())
                .build();
    }

    
    
}
