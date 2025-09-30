package com.lostandfound.network.service;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;

import com.lostandfound.network.dto.AuthResponse;
import com.lostandfound.network.dto.LoginRequest;
import com.lostandfound.network.dto.RegisterRequest;
import com.lostandfound.network.model.User;
import com.lostandfound.network.repository.UserRepository;

import org.springframework.security.authentication.AuthenticationManager;

// Removed unused import: import java.util.ArrayList;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request){
        // Check if a user with the given email already exists.
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            // If the user exists, throw an exception to prevent duplicate registration.
            throw new IllegalStateException("Email address is already in use. Please use a different email.");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        // Generate a JWT for the newly registered user.
        String jwtToken = jwtService.generateToken(user); // User now implements UserDetails

        // Return the token in the response.
        return new AuthResponse(jwtToken);
    }
    

    public AuthResponse login(LoginRequest request){
        // THIS LINE AUTHENTICATES THE USER, IF THE CREDENTIALS ARE BAD IT WILL THROW EXCEPTION
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // IF AUTHENTICATION IS SUCCESSFUL, FIND THE USER IN THE DATABASE
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        // GENERATE A JWT FOR THE AUTHENTICATED USER (User now implements UserDetails)
        String jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken);
    }
    
}
