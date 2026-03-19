package com.keros.keros_backend.Repository;

import com.keros.keros_backend.Model.Chat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, UUID> {

    @EntityGraph(attributePaths = {"createdBy"})
    List<Chat> findByCreatedByIdOrderByLastMessageAtDesc(UUID userId);
}