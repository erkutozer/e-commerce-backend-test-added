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
    void registerShouldCreateUserWhenUserCorrect(){

        RegisterRequestDto requestDto = new RegisterRequestDto(
                "erkut",
                "erkut@erkut.com",
                "12345678"
        );

        when(userRepository.existsByEmail("erkut@erkut.com"))
                .thenReturn(false);


        when(jwtService.generateToken(any(User.class)))
                .thenReturn("fake-token");

        when(passwordEncoder.encode("12345678"))
                .thenReturn("hashed");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });
        when(jwtService.getExpirationInSeconds())
                .thenReturn(3600L);

        AuthResponseDto response = authService.register(requestDto);

        assertNotNull(response);
        assertEquals("fake-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        assertNotNull(response.user());
        assertEquals(1L, response.user().id());
        assertEquals("erkut@erkut.com", response.user().email());
        assertEquals("erkut", response.user().fullName());
        assertEquals(Role.USER, response.user().role());

        verify(jwtService).generateToken(any(User.class));
        verify(passwordEncoder).encode("12345678");
        verify(userRepository).save(any(User.class));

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
        user.setPasswordHashed("hashed");
        user.setRole(Role.USER);

        when(userRepository.findByEmail("selin@selin.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("12345678", "hashed"))
                .thenReturn(true);
        when(jwtService.generateToken(user))
                .thenReturn("fake-token");

        when(jwtService.getExpirationInSeconds())
                .thenReturn(3600L);

        // ACT

        AuthResponseDto response = authService.login(requestDto);

        // ASSERT

        assertNotNull(response);
        assertEquals("fake-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        assertNotNull(response.user());
        assertEquals(1L, response.user().id());
        assertEquals("selin@selin.com", response.user().email());
        assertEquals("selin", response.user().fullName());
        assertEquals(Role.USER, response.user().role());

        verify(passwordEncoder).matches("12345678", "hashed");
        verify(userRepository).findByEmail("selin@selin.com");
        verify(jwtService).generateToken(user);
    }

    @Test
    void loginShouldThrowErrorWhenEmailNotExist() {


        LoginRequestDto requestDto = new LoginRequestDto(
                "erkut@erkut.com",
                "12345678"
        );

        when(userRepository.findByEmail("erkut@erkut.com"))
                .thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(requestDto)
        );

        verify(userRepository).findByEmail("erkut@erkut.com");
        verifyNoInteractions(jwtService, passwordEncoder);


    }

    @Test
    void meShouldReturnUserWhenUserCorrect() {

        // ARRANGE

       User user = new User();
       user.setId(1L);
       user.setPasswordHashed("hashed");
       user.setEmail("erkut@erkut.com");
       user.setFullName("erkut");
       user.setRole(Role.USER);

       when(userRepository.findById(1L))
               .thenReturn(Optional.of(user));

       // ACT

       UserResponseDto response = authService.me(1L);

       // ASSERT

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("erkut", response.fullName());
        assertEquals("erkut@erkut.com", response.email());
        assertEquals(Role.USER, response.role());

        verify(userRepository).findById(1L);


    }

    @Test
    void meShouldThrowExceptionWhenUserNotExist(){

      // ARRANGE

        User user = new User();
        user.setId(999L);
        user.setFullName("erkut");
        user.setEmail("erkut@erkut.com");
        user.setRole(Role.USER);
        user.setPasswordHashed("hashed");

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        RecordNotFoundException exception = assertThrows(
                RecordNotFoundException.class,
                () -> authService.me(999L)
        );

        assertEquals("999'e ait bir kullanıcı yok!", exception.getMessage());
        verify(userRepository).findById(999L);

    }




}
