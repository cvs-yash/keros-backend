package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Request.LoginRequest;
import com.keros.keros_backend.DTO.Request.RegisterRequest;
import com.keros.keros_backend.DTO.Response.AuthResponse;

public interface UserService {
    AuthResponse register(RegisterRequest req);
    AuthResponse login(LoginRequest req);
}