package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Response.ChatResponse;
import com.keros.keros_backend.Model.User;

import java.util.List;
import java.util.UUID;

public interface ChatService {
    ChatResponse createChat(User creator, String title);
    List<ChatResponse> getUserChats(UUID userId);
    ChatResponse getChat(UUID chatId, UUID requesterId);
    void deleteChat(UUID chatId, UUID requesterId);
}