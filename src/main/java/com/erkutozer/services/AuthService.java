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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtService jwtService;


    @Transactional
    public AuthResponseDto register(RegisterRequestDto requestDto) {

        String email = mailNormalizer(requestDto.email());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateRecordException(email + "'e kayıtlı bir kullanıcı zaten var");
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(requestDto.fullName());
        user.setPasswordHashed(passwordEncoder.encode(requestDto.password()));
        user.setRole(Role.USER);

        return buildAuth(userRepository.save(user));
    }

    @Transactional
    public AuthResponseDto login(LoginRequestDto requestDto) {

        String email = mailNormalizer(requestDto.email());


        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(requestDto.password(), u.getPasswordHashed()))
                .orElseThrow(() -> new InvalidCredentialsException("Lütfen kullanıcı bilgilerinizi kontrol edin!"));
        return buildAuth(user);
    }

    @Transactional
    public UserResponseDto me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundException(userId + "'e ait bir kullanıcı yok!"));
        return UserResponseDto.from(user);
    }

    private String mailNormalizer(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }


    public AuthResponseDto buildAuth(User user) {
        return new AuthResponseDto(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationInSeconds(),
                UserResponseDto.from(user)
        );
    }
}
