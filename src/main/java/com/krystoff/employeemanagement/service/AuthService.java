package com.krystoff.employeemanagement.service;

import com.krystoff.employeemanagement.dto.AuthResponse;
import com.krystoff.employeemanagement.dto.RegisterRequest;
import com.krystoff.employeemanagement.model.Role;
import com.krystoff.employeemanagement.model.User;
import com.krystoff.employeemanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register (RegisterRequest registerRequest) {

        if(userRepository.existsByUsername(registerRequest.getUsername())){
            throw new IllegalArgumentException("Username is already taken: " + registerRequest.getUsername());
        }
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());

        User user = new User(registerRequest.getUsername(), encodedPassword, Role.USER);
        User savedUser = userRepository.save(user);

        return new AuthResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole(),
                "User registered successfully"
        );
    }

}
