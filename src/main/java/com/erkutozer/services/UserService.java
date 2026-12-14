package com.erkutozer.services;


import com.erkutozer.dto.UserRequestDto;
import com.erkutozer.dto.UserResponseDto;
import com.erkutozer.exception.RecordNotFoundException;
import com.erkutozer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public List<UserResponseDto> getAllUsers(){
        return userRepository.findAll().stream().map(UserResponseDto::from).toList();
    }

    public UserResponseDto findUserByEmail(UserRequestDto request){

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(email)
                .map(UserResponseDto::from)
                .orElseThrow(() -> new RecordNotFoundException(email + " 'e bağlı bir kullanıcı yok!"));
    }

    public boolean isUserExist(String email){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.existsByEmail(normalizedEmail);
    }

}
