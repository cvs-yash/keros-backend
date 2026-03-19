package com.keros.keros_backend.DTO.Response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ChatResponse {
    private UUID id;
    private String title;
    private UserResponse createdBy;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}