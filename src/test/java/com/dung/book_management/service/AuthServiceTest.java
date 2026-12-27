package com.dung.book_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.dung.book_management.dto.request.LoginRequest;
import com.dung.book_management.dto.request.RegisterRequest;
import com.dung.book_management.dto.response.LoginResponse;
import com.dung.book_management.exception.DuplicateUsernameException;
import com.dung.book_management.exception.InvalidCredentialsException;
import com.dung.book_management.model.User;
import com.dung.book_management.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    JwtService jwtService;
    @InjectMocks
    AuthService authService;

    @Test
    void login_shouldReturnToken_whenPasswordIsCorrect() {
        User user = new User("dung", "chuoi-bam", "USER");
        when(userRepository.findByUsername("dung")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "chuoi-bam")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("token-gia");
        LoginResponse response = authService.login(new LoginRequest("dung", "123456"));
        assertEquals("token-gia", response.token());
    }

    @Test
    void login_shouldThrowInvalidCredentials_whenPasswordIsWrong() {
        User user = new User("dung", "chuoi-bam", "USER");
        when(userRepository.findByUsername("dung")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("sai-mat-khau", "chuoi-bam")).thenReturn(false);

        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("dung", "sai-mat-khau")));
        assertEquals("Sai username hoac mat khau", ex.getMessage());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_shouldThrowInvalidCredentials_whenUsernameDoesNotExist() {
        when(userRepository.findByUsername("khong-ton-tai")).thenReturn(Optional.empty());
        InvalidCredentialsException ex = assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("khong-ton-tai", "123456")));
        assertEquals("Sai username hoac mat khau", ex.getMessage());
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void register_shouldThrowDuplicate_whenUsernameExists() {
        when(userRepository.existsByUsername("dung")).thenReturn(true);
        DuplicateUsernameException ex = assertThrows(
                DuplicateUsernameException.class,
                () -> authService.register(new RegisterRequest("dung", "123456")));
        assertEquals("User name dung da ton tai", ex.getMessage());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldSavedHashedPassword() {
        when(passwordEncoder.encode("123456")).thenReturn("chuoi-bam");
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        authService.register(new RegisterRequest("dung", "123456"));
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("chuoi-bam", captor.getValue().getPassword());
        assertEquals("USER", captor.getValue().getRole());
    }
}
