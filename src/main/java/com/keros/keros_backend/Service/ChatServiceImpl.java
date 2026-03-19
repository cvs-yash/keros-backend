package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Response.ChatResponse;
import com.keros.keros_backend.DTO.Response.UserResponse;
import com.keros.keros_backend.Model.Chat;
import com.keros.keros_backend.Model.User;
import com.keros.keros_backend.Repository.ChatRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatServiceImpl implements ChatService {

    private final ChatRepository chatRepository;

    @Override
    public ChatResponse createChat(User creator, String title) {
        Chat chat = Chat.builder()
                .createdBy(creator)
                .title(title)
                .lastMessageAt(LocalDateTime.now())
                .build();

        Chat saved = chatRepository.save(chat);

        return ChatResponse.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .createdBy(UserResponse.builder()
                        .id(creator.getId())
                        .username(creator.getUsername())
                        .displayName(creator.getDisplayName())
                        .build())
                .lastMessageAt(saved.getLastMessageAt())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatResponse> getUserChats(UUID userId) {
        return chatRepository.findByCreatedByIdOrderByLastMessageAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChatResponse getChat(UUID chatId, UUID requesterId) {
        Chat chat = findAndVerifyAccess(chatId, requesterId);
        return toResponse(chat);
    }

    @Override
    public void deleteChat(UUID chatId, UUID requesterId) {
        Chat chat = findAndVerifyAccess(chatId, requesterId);
        chatRepository.delete(chat);
    }

    public Chat findAndVerifyAccess(UUID chatId, UUID requesterId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new EntityNotFoundException("Chat not found"));
        if (!chat.getCreatedBy().getId().equals(requesterId))
            throw new RuntimeException("Not your chat");
        return chat;
    }

    private ChatResponse toResponse(Chat chat) {
        return ChatResponse.builder()
                .id(chat.getId())
                .title(chat.getTitle())
                .createdBy(UserResponse.builder()
                        .id(chat.getCreatedBy().getId())
                        .username(chat.getCreatedBy().getUsername())
                        .displayName(chat.getCreatedBy().getDisplayName())
                        .build())
                .lastMessageAt(chat.getLastMessageAt())
                .createdAt(chat.getCreatedAt())
                .build();
    }
}