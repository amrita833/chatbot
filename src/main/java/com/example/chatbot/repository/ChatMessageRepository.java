package com.example.chatbot.repository;

import com.example.chatbot.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId);

    @Query("""
           SELECT c.conversationId
           FROM ChatMessage c
           GROUP BY c.conversationId
           ORDER BY MAX(c.createdAt) DESC
           """)
    List<String> findAllConversationIds();
}