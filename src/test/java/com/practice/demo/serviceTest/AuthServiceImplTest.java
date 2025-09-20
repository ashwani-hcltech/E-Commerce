package com.practice.demo.serviceTest;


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
import com.practice.demo.service.AuthServiceImpl;
import com.practice.demo.service.RefreshTokenService;
import com.practice.demo.utility.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- createUser ------------------
    @Test
    void testCreateUser_Success() {
        RegistrationDto dto = new RegistrationDto();
        dto.setEmail("test@example.com");
        dto.setPassword("password");

        when(userRegistrationRepo.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(modelMapper.map(dto, UserRegistrationEntity.class)).thenReturn(new UserRegistrationEntity());
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPassword");

        String result = authService.createUser(dto);

        assertEquals("User registered successfully", result);
        verify(userRegistrationRepo, times(1)).save(any(UserRegistrationEntity.class));
    }

    @Test
    void testCreateUser_EmailAlreadyExists() {
        RegistrationDto dto = new RegistrationDto();
        dto.setEmail("test@example.com");

        when(userRegistrationRepo.findByEmail(dto.getEmail()))
                .thenReturn(Optional.of(new UserRegistrationEntity()));

        assertThrows(EmailAlreadyExistsException.class, () -> authService.createUser(dto));
    }

    // ---------------- login ------------------
    @Test
    void testLogin_Success() {
        LoginDto dto = new LoginDto();
        dto.setEmail("test@example.com");
        dto.setPassword("password");

        Authentication auth = mock(Authentication.class);
        User userDetails = new User("test@example.com", "password", java.util.Collections.emptyList());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(auth.getPrincipal()).thenReturn(userDetails);

        when(jwtUtils.generateToken(userDetails)).thenReturn("jwtToken");

        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setRefreshToken("refresh123");
        when(refreshTokenService.createRefreshToken(dto.getEmail())).thenReturn(refreshTokenEntity);

        UserRegistrationEntity userEntity = new UserRegistrationEntity();
        userEntity.setId(UUID.randomUUID().toString());
        userEntity.setEmail(dto.getEmail());
        when(userRegistrationRepo.findByEmail(dto.getEmail())).thenReturn(Optional.of(userEntity));

        LoginResponse response = authService.login(dto);

        assertNotNull(response);
        assertEquals(dto.getEmail(), response.getEmail());
        assertEquals("jwtToken", response.getToken());
        assertEquals("refresh123", response.getRefreshToken());
    }

    @Test
    void testLogin_UserNotFound() {
        LoginDto dto = new LoginDto();
        dto.setEmail("notfound@example.com");
        dto.setPassword("password");

        Authentication auth = mock(Authentication.class);
        User userDetails = new User(dto.getEmail(), "password", java.util.Collections.emptyList());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(auth.getPrincipal()).thenReturn(userDetails);

        when(jwtUtils.generateToken(userDetails)).thenReturn("jwtToken");
        when(refreshTokenService.createRefreshToken(dto.getEmail()))
                .thenReturn(new RefreshTokenEntity());

        when(userRegistrationRepo.findByEmail(dto.getEmail())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authService.login(dto));
    }

    // ---------------- logOut ------------------
    @Test
    void testLogout_Success() {
        String refreshToken = "validToken";
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setRefreshToken(refreshToken);

        when(refreshTokenRepo.findByRefreshToken(refreshToken)).thenReturn(Optional.of(entity));

        authService.logOut(refreshToken);

        verify(refreshTokenRepo, times(1)).delete(entity);
    }

    @Test
    void testLogout_InvalidToken() {
        String refreshToken = "invalidToken";
        when(refreshTokenRepo.findByRefreshToken(refreshToken)).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> authService.logOut(refreshToken));
    }

    // ---------------- deleteAccount ------------------
    @Test
    void testDeleteAccount_Success() {
        String email = "test@example.com";
        UserRegistrationEntity user = new UserRegistrationEntity();
        user.setEmail(email);

        when(userRegistrationRepo.findByEmail(email)).thenReturn(Optional.of(user));

        String result = authService.deleteAccount(email);

        assertEquals("Account deleted successfully", result);
        verify(refreshTokenRepo, times(1)).deleteByUser(user);
        verify(userRegistrationRepo, times(1)).delete(user);
    }

    @Test
    void testDeleteAccount_UserNotFound() {
        String email = "notfound@example.com";
        when(userRegistrationRepo.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class,
                () -> authService.deleteAccount(email));
    }
}

