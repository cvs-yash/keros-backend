package com.keros.keros_backend.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateChatRequest {
    @NotBlank
    private String title;
}