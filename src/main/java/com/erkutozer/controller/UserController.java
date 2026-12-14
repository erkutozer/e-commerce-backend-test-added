package com.erkutozer.controller;

import com.erkutozer.dto.UserRequestDto;
import com.erkutozer.dto.UserResponseDto;
import com.erkutozer.services.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/all")
    public List<UserResponseDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping("/findByMail")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDto findUserByEmail(@RequestBody @Valid UserRequestDto request) {
        return userService.findUserByEmail(request);
    }

    @PostMapping("/findIfExist")
    @ResponseStatus(HttpStatus.OK)
    public boolean isUserExist(@RequestBody @Email String email) {
        return userService.isUserExist(email.trim().toLowerCase(Locale.ROOT));
    }

}
