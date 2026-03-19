package com.keros.keros_backend.Controller;

import com.keros.keros_backend.DTO.Request.EditMessageRequest;
import com.keros.keros_backend.DTO.Request.SendMessageRequest;
import com.keros.keros_backend.DTO.Response.MessageResponse;
import com.keros.keros_backend.Model.User;
import com.keros.keros_backend.Repository.UserRepository;
import com.keros.keros_backend.Service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<MessageResponse> send(
            @PathVariable UUID chatId,
            @RequestParam UUID userId,
            @Valid @RequestBody SendMessageRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.status(201).body(messageService.sendMessage(user, chatId, req));
    }

    @GetMapping
    public ResponseEntity<Page<MessageResponse>> list(
            @PathVariable UUID chatId,
            @RequestParam UUID userId,
            Pageable pageable) {
        return ResponseEntity.ok(messageService.getMessages(chatId, userId, pageable));
    }

    @PatchMapping("/{messageId}")
    public ResponseEntity<MessageResponse> edit(
            @PathVariable UUID chatId,
            @PathVariable UUID messageId,
            @RequestParam UUID userId,
            @Valid @RequestBody EditMessageRequest req) {
        return ResponseEntity.ok(messageService.editMessage(messageId, userId, req));
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID chatId,
            @PathVariable UUID messageId,
            @RequestParam UUID userId) {
        messageService.deleteMessage(messageId, userId);
        return ResponseEntity.noContent().build();
    }
}
