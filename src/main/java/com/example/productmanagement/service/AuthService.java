package com.example.productmanagement.service;

import com.example.productmanagement.dto.request.LoginRequest;
import com.example.productmanagement.dto.request.RegisterRequest;
import com.example.productmanagement.dto.response.AuthResponse;

public interface AuthService {
    void register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
