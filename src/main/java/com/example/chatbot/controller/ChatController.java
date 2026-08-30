package com.example.chatbot.controller;

import com.example.chatbot.entity.ChatMessage;
import com.example.chatbot.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // ==========================================
    // SEND CHAT MESSAGE
    // ==========================================

    @GetMapping("/chat")
    public ResponseEntity<String> chat(
            @RequestParam String message,
            @RequestParam(defaultValue = "amrita-chat")
            String conversationId
    ) {

        try {

            if (message == null || message.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body("Message cannot be empty.");
            }

            String response =
                    chatService.chat(
                            conversationId,
                            message
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            System.err.println(
                    "Chat error: " + e.getMessage()
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            "Sorry, I couldn't process your request right now."
                    );
        }
    }


    // ==========================================
    // GET CHAT HISTORY
    // ==========================================

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(
            @RequestParam(
                    defaultValue = "amrita-chat"
            )
            String conversationId
    ) {

        try {

            List<ChatMessage> history =
                    chatService.getHistory(
                            conversationId
                    );

            return ResponseEntity.ok(history);

        } catch (Exception e) {

            System.err.println(
                    "History error: " +
                            e.getMessage()
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            "Unable to load chat history."
                    );
        }
    }


    // ==========================================
    // GET ALL CONVERSATIONS
    // ==========================================

    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations() {

        try {

            List<String> conversations =
                    chatService.getConversationIds();

            return ResponseEntity.ok(
                    conversations
            );

        } catch (Exception e) {

            System.err.println(
                    "Conversation error: " +
                            e.getMessage()
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            "Unable to load conversations."
                    );
        }
    }
}