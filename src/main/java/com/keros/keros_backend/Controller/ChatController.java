package com.keros.keros_backend.Controller;

import com.keros.keros_backend.DTO.Request.CreateChatRequest;
import com.keros.keros_backend.DTO.Response.ChatResponse;
import com.keros.keros_backend.Model.User;
import com.keros.keros_backend.Repository.UserRepository;
import com.keros.keros_backend.Service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ChatResponse> create(
            @RequestParam UUID userId,
            @Valid @RequestBody CreateChatRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.status(201).body(chatService.createChat(user, req.getTitle()));
    }

    @GetMapping
    public ResponseEntity<List<ChatResponse>> list(@RequestParam UUID userId) {
        return ResponseEntity.ok(chatService.getUserChats(userId));
    }

    @GetMapping("/{chatId}")
    public ResponseEntity<ChatResponse> get(
            @PathVariable UUID chatId,
            @RequestParam UUID userId) {
        return ResponseEntity.ok(chatService.getChat(chatId, userId));
    }

    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID chatId,
            @RequestParam UUID userId) {
        chatService.deleteChat(chatId, userId);
        return ResponseEntity.noContent().build();
    }
}