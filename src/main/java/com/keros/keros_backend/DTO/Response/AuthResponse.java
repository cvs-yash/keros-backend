package com.keros.keros_backend.DTO.Response;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class AuthResponse {
    private UUID id;
    private String username;
    private String email;
    private String displayName;
    private String message;
}