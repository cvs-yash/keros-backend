package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Request.EditMessageRequest;
import com.keros.keros_backend.DTO.Request.SendMessageRequest;
import com.keros.keros_backend.DTO.Response.MessageResponse;
import com.keros.keros_backend.DTO.Response.UserResponse;
import com.keros.keros_backend.Model.Chat;
import com.keros.keros_backend.Model.Message;
import com.keros.keros_backend.Model.User;
import com.keros.keros_backend.Repository.ChatRepository;
import com.keros.keros_backend.Repository.MessageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.nio.file.AccessDeniedException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository    chatRepository;
    private final ChatServiceImpl   chatService;

    @Override
    public MessageResponse sendMessage(User sender, UUID chatId, SendMessageRequest req) {
        Chat chat = chatService.findAndVerifyAccess(chatId, sender.getId());

        Message message = messageRepository.save(Message.builder()
                .chat(chat)
                .sender(sender)
                .content(req.getContent())
                .build());

        chat.setLastMessageAt(message.getCreatedAt());
        chatRepository.save(chat);

        return toResponse(message);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessages(UUID chatId, UUID requesterId, Pageable pageable) {
        chatService.findAndVerifyAccess(chatId, requesterId);
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId, pageable)
                .map(this::toResponse);
    }

    @Override
    public MessageResponse editMessage(UUID messageId, UUID editorId, EditMessageRequest req) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getSender().getId().equals(editorId))
            throw new RuntimeException("Cannot edit another user's message");

        message.setContent(req.getContent());
        message.setEdited(true);
        return toResponse(messageRepository.save(message));
    }

    @Override
    public void deleteMessage(UUID messageId, UUID requesterId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getSender().getId().equals(requesterId))
            throw new RuntimeException("Cannot delete another user's message");

        messageRepository.delete(message);
    }

    private MessageResponse toResponse(Message m) {
        return MessageResponse.builder()
                .id(m.getId())
                .chatId(m.getChat().getId())
                .sender(UserResponse.builder()
                        .id(m.getSender().getId())
                        .username(m.getSender().getUsername())
                        .displayName(m.getSender().getDisplayName())
                        .build())
                .content(m.getContent())
                .isEdited(m.isEdited())
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt())
                .build();
    }
}