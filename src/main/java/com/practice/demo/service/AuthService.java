package com.practice.demo.service;

import com.practice.demo.dto.LoginDto;
import com.practice.demo.utility.LoginResponse;
import com.practice.demo.dto.RegistrationDto;
public interface AuthService {

    String createUser(RegistrationDto request );
    LoginResponse login(LoginDto request);

    void logOut(String refreshToken);
    String deleteAccount(String email);

}
