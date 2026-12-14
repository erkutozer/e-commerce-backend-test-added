package com.erkutozer.services;

import com.erkutozer.dto.AuthResponseDto;
import com.erkutozer.dto.LoginRequestDto;
import com.erkutozer.dto.RegisterRequestDto;
import com.erkutozer.dto.UserResponseDto;
import com.erkutozer.entity.Role;
import com.erkutozer.entity.User;
import com.erkutozer.exception.DuplicateRecordException;
import com.erkutozer.exception.InvalidCredentialsException;
import com.erkutozer.exception.RecordNotFoundException;
import com.erkutozer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerShouldCreateUserSuccessfully() {

        // ARRANGE - Test için gerekli ortamı hazırla


        RegisterRequestDto requestDto = new RegisterRequestDto(
                "Erkut",
                "erkut@selin.com",
                "12345678"
        );

        when(userRepository.existsByEmail("erkut@selin.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("12345678"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("fake-jwt-token");

        when(jwtService.getExpirationInSeconds())
                .thenReturn(3600L);

        // ACT - Test etmek istediğimiz metodu çalıştır

        AuthResponseDto response = authService.register(requestDto);

        // ASSERT - Sonuçları kontrol et

        assertNotNull(response);

        assertEquals("fake-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        assertNotNull(response.user());
        assertEquals(1L, response.user().id());
        assertEquals("erkut@selin.com", response.user().email());
        assertEquals("Erkut", response.user().fullName());
        assertEquals(Role.USER, response.user().role());

        verify(userRepository).save(any(User.class));

        verify(passwordEncoder).encode("12345678");

        verify(jwtService).generateToken(any(User.class));

    }

    @Test
    void registerShouldThrowExceptionWhenDuplicateEmail() {

        // ARRANGE
        RegisterRequestDto requestDto = new RegisterRequestDto(
                "erkut",
                "erkut@osman.com",
                "12345678"
        );

        when(userRepository.existsByEmail("erkut@osman.com"))
                .thenReturn(true);

        DuplicateRecordException exception = assertThrows(
                DuplicateRecordException.class,
                () -> authService.register(requestDto)
        );

        assertEquals("erkut@osman.com'e kayıtlı bir kullanıcı zaten var", exception.getMessage());

        verify(userRepository).existsByEmail("erkut@osman.com");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, jwtService);

    }

    @Test
    void loginShouldBeCorrectWhenCredentialsCorrect() {

        // ARRANGE
        LoginRequestDto requestDto = new LoginRequestDto(
                "selin@selin.com",
                "12345678"
        );

        User user = new User();
        user.setId(1L);
        user.setFullName("selin");
        user.setEmail("selin@selin.com");
        user.setPasswordHashed("hashedPassword");
        user.setRole(Role.USER);

        when(userRepository.findByEmail("selin@selin.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("12345678", "hashedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("fake-jwt");
        when(jwtService.getExpirationInSeconds())
                .thenReturn(3600L);


        // ACT

        AuthResponseDto response = authService.login(requestDto);

        // ASSERT

        assertNotNull(response);

        assertEquals("fake-jwt", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        assertNotNull(response.user());

        assertEquals(1L, response.user().id());
        assertEquals("selin@selin.com", response.user().email());
        assertEquals("selin", response.user().fullName());
        assertEquals(Role.USER, response.user().role());

        verify(userRepository).findByEmail("selin@selin.com");
        verify(passwordEncoder).matches("12345678", "hashedPassword");
        verify(jwtService).generateToken(user);
    }

    @Test
    void loginShouldThrowErrorWhenEmailNotExist() {

        LoginRequestDto requestDto = new LoginRequestDto(
                "unknown@email.com",
                "12345678"
        );

        when(userRepository.findByEmail("unknown@email.com"))
                .thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(requestDto)
        );

        assertEquals("Lütfen kullanıcı bilgilerinizi kontrol edin!", exception.getMessage());

        verify(userRepository).findByEmail("unknown@email.com");
        verifyNoInteractions(passwordEncoder, jwtService);

    }

    @Test
    void meShouldReturnUserWhenUserCorrect() {

        User user = new User();

        user.setId(1L);
        user.setFullName("erkut");
        user.setEmail("erkut@erkut.com");
        user.setPasswordHashed("hashed");
        user.setRole(Role.USER);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));


        UserResponseDto response = authService.me(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("erkut", response.fullName());
        assertEquals("erkut@erkut.com", response.email());
        assertEquals(Role.USER, response.role());

        verify(userRepository).findById(1L);

    }

    @Test
    void meShouldThrowExceptionWhenUserNotExist(){

        Long userId = 999L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> authService.me(userId)
        );

        assertEquals("999'e ait bir kullanıcı yok!", exception.getMessage());

        verify(userRepository).findById(userId);

    }




}
