package com.dung.book_management.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dung.book_management.dto.request.LoginRequest;
import com.dung.book_management.dto.request.RegisterRequest;
import com.dung.book_management.dto.response.LoginResponse;
import com.dung.book_management.dto.response.UserResponse;
import com.dung.book_management.exception.DuplicateUsernameException;
import com.dung.book_management.exception.InvalidCredentialsException;
import com.dung.book_management.model.User;
import com.dung.book_management.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUsernameException(request.username());
        }
        String hashed = passwordEncoder.encode(request.password());
        User user = userRepository.save(new User(request.username(), hashed, "USER"));
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException());
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return new LoginResponse(jwtService.generateToken(user));
    }
}
