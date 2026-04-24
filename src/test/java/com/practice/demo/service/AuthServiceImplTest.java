package com.practice.demo.service;

import com.practice.demo.dto.LoginDto;
import com.practice.demo.dto.RegistrationDto;
import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.exception.EmailAlreadyExistsException;
import com.practice.demo.exception.InvalidRefreshTokenException;
import com.practice.demo.exception.UserNotFoundException;
import com.practice.demo.repository.RefreshTokenRepo;
import com.practice.demo.repository.UserRegistrationRepo;
import com.practice.demo.security.JwtUtils;
import com.practice.demo.utility.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRegistrationRepo userRegistrationRepo;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private RefreshTokenRepo refreshTokenRepo;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegistrationDto registrationDto;
    private UserRegistrationEntity userEntity;
    private LoginDto loginDto;

    @BeforeEach
    public void setUp() {
        registrationDto = new RegistrationDto();
        registrationDto.setEmail("test@example.com");
        registrationDto.setPassword("password123");

        userEntity = new UserRegistrationEntity();
        userEntity.setId("user123");
        userEntity.setEmail("test@example.com");
        userEntity.setPassword("encodedPassword");

        loginDto = new LoginDto();
        loginDto.setEmail("test@example.com");
        loginDto.setPassword("password123");
    }

    @Test
    public void testCreateUserSuccess() {
        when(userRegistrationRepo.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(modelMapper.map(registrationDto, UserRegistrationEntity.class)).thenReturn(userEntity);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRegistrationRepo.save(any(UserRegistrationEntity.class))).thenReturn(userEntity);

        String result = authService.createUser(registrationDto);

        assertEquals("User registered successfully", result);
        verify(userRegistrationRepo, times(1)).save(any(UserRegistrationEntity.class));
    }

    @Test
    public void testCreateUserEmailAlreadyExists() {
        when(userRegistrationRepo.findByEmail("test@example.com")).thenReturn(Optional.of(userEntity));

        assertThrows(EmailAlreadyExistsException.class, () -> {
            authService.createUser(registrationDto);
        });
    }

    @Test
    public void testLoginSuccess() {
        UserDetails userDetails = new User("test@example.com", "password123", new ArrayList<>());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtUtils.generateToken(userDetails)).thenReturn("jwt-token");
        when(userRegistrationRepo.findByEmail("test@example.com")).thenReturn(Optional.of(userEntity));

        RefreshTokenEntity refreshToken = new RefreshTokenEntity();
        refreshToken.setRefreshToken("refresh-token");
        when(refreshTokenService.createRefreshToken("test@example.com")).thenReturn(refreshToken);

        LoginResponse response = authService.login(loginDto);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("jwt-token", response.getToken());
        assertEquals("refresh-token", response.getRefreshToken());
    }

    @Test
    public void testLoginUserNotFound() {
        UserDetails userDetails = new User("test@example.com", "password123", new ArrayList<>());
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRegistrationRepo.findByEmail("test@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            authService.login(loginDto);
        });
    }

    @Test
    public void testLogOutSuccess() {
        RefreshTokenEntity tokenEntity = new RefreshTokenEntity();
        tokenEntity.setRefreshToken("refresh-token");

        when(refreshTokenRepo.findByRefreshToken("refresh-token")).thenReturn(Optional.of(tokenEntity));
        doNothing().when(refreshTokenRepo).delete(tokenEntity);

        authService.logOut("refresh-token");

        verify(refreshTokenRepo, times(1)).delete(tokenEntity);
    }

    @Test
    public void testLogOutInvalidToken() {
        when(refreshTokenRepo.findByRefreshToken("invalid-token")).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> {
            authService.logOut("invalid-token");
        });
    }

    @Test
    public void testDeleteAccountSuccess() {
        when(userRegistrationRepo.findByEmail("test@example.com")).thenReturn(Optional.of(userEntity));
        doNothing().when(refreshTokenRepo).deleteByUser(userEntity);
        doNothing().when(userRegistrationRepo).delete(userEntity);

        String result = authService.deleteAccount("test@example.com");

        assertEquals("Account deleted successfully", result);
        verify(userRegistrationRepo, times(1)).delete(userEntity);
    }

    @Test
    public void testDeleteAccountUserNotFound() {
        when(userRegistrationRepo.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> {
            authService.deleteAccount("nonexistent@example.com");
        });
    }
}

