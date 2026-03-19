package com.keros.keros_backend.Service;

import com.keros.keros_backend.DTO.Request.EditMessageRequest;
import com.keros.keros_backend.DTO.Request.SendMessageRequest;
import com.keros.keros_backend.DTO.Response.MessageResponse;
import com.keros.keros_backend.Model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface MessageService {
    MessageResponse sendMessage(User sender, UUID chatId, SendMessageRequest req);
    Page<MessageResponse> getMessages(UUID chatId, UUID requesterId, Pageable pageable);
    MessageResponse editMessage(UUID messageId, UUID editorId, EditMessageRequest req);
    void deleteMessage(UUID messageId, UUID requesterId);
}