package com.erkutozer.services;


import com.erkutozer.entity.Role;
import com.erkutozer.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTest {


    @Test
    void getExpirationInSecondsShouldReturnCorrectValue() {

        // ARRANGE

        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        JwtService jwtService = new JwtService(jwtEncoder, 60L);


        long expirationInSeconds = jwtService.getExpirationInSeconds();

        assertEquals(3600L, expirationInSeconds);

    }

    @Test
    void generateTokenShouldReturnCorrectValue() {

        // ARRANGE

        User user = new User();
        user.setId(1L);
        user.setEmail("erkut@erkut.com");
        user.setPasswordHashed("hashed");
        user.setFullName("erkut");
        user.setRole(Role.USER);

        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        JwtService jwtService = new JwtService(jwtEncoder, 60L);
        Jwt jwt = mock(Jwt.class);

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        when(jwt.getTokenValue())
                .thenReturn("fake-token");


        // ACT

        String token = jwtService.generateToken(user);

        // ASSERT

        assertNotNull(token);
        assertEquals("fake-token", token);

        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));


    }


}
