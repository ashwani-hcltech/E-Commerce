package com.practice.demo.service;

import com.practice.demo.dto.LoginDto;
import com.practice.demo.exception.InvalidRefreshTokenException;
import com.practice.demo.repository.RefreshTokenRepo;
import com.practice.demo.utility.LoginResponse;
import com.practice.demo.dto.RegistrationDto;
import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.exception.EmailAlreadyExistsException;
import com.practice.demo.exception.UserNotFoundException;
import com.practice.demo.repository.UserRegistrationRepo;
import com.practice.demo.security.JwtUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService{

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final UserRegistrationRepo userRegistrationRepo;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepo refreshTokenRepo;

    public AuthServiceImpl(UserRegistrationRepo userRegistrationRepo, ModelMapper modelMapper, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtils jwtUtils, RefreshTokenService refreshTokenService, RefreshTokenRepo refreshTokenRepo) {
        this.userRegistrationRepo = userRegistrationRepo;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepo = refreshTokenRepo;
    }



    @Override
    public String createUser(RegistrationDto request) {
        logger.info("Registering user with email: {}", request.getEmail());
        userRegistrationRepo.findByEmail(request.getEmail()).ifPresent(user -> {
            throw new EmailAlreadyExistsException("Email is already registered");
        });

        UserRegistrationEntity user = toUserEntity(request);
        userRegistrationRepo.save(user);
        return "User registered successfully";
    }

    private UserRegistrationEntity toUserEntity(RegistrationDto dto) {
        UserRegistrationEntity user = modelMapper.map(dto, UserRegistrationEntity.class);
        user.setId(UUID.randomUUID().toString());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setCreated_at(LocalDateTime.now());
        return user;
    }

    @Override
    public LoginResponse login(LoginDto request) {
        logger.info("Attempting login for user: {}", request.getEmail());
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );


        // Get user details
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String token = jwtUtils.generateToken(userDetails);
        RefreshTokenEntity refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

        UserRegistrationEntity user = userRegistrationRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + request.getEmail()));

        return buildLoginResponse(user, token, refreshToken.getRefreshToken());
    }

    private LoginResponse buildLoginResponse(UserRegistrationEntity user, String token, String refreshToken) {
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        return response;
    }

    @Override
    public void logOut(String refreshToken) {
        logger.info("Attempting to delete refresh token: {}", refreshToken);

        Optional<RefreshTokenEntity> existingToken = refreshTokenRepo.findByRefreshToken(refreshToken);

        if (existingToken.isPresent()) {
            refreshTokenRepo.delete(existingToken.get());
            logger.info("Refresh token deleted successfully: {}", refreshToken);
        } else {
            logger.warn("Invalid refresh token attempted for deletion: {}", refreshToken);
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }
    }

    @Override
    public String deleteAccount(String email) {
        UserRegistrationEntity user = userRegistrationRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        refreshTokenRepo.deleteByUser(user);
        userRegistrationRepo.delete(user);
        return "Account deleted successfully";
    }
}
