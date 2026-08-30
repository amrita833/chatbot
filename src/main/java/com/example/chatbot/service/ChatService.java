package com.example.chatbot.service;

import com.example.chatbot.entity.ChatMessage;
import com.example.chatbot.repository.ChatMessageRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatMessageRepository repository;
    private final RagService ragService;

    public ChatService(
            ChatClient.Builder builder,
            ChatMessageRepository repository,
            RagService ragService
    ) {
        this.chatClient = builder.build();
        this.repository = repository;
        this.ragService = ragService;
    }

    // ==========================================
    // CHAT WITH GEMINI + RAG
    // ==========================================

    public String chat(
            String conversationId,
            String userMessage
    ) {

        // 1. Save user message
        ChatMessage userChat =
                new ChatMessage(
                        conversationId,
                        "user",
                        userMessage
                );

        repository.save(userChat);


        // 2. Retrieve relevant document chunks
        List<Document> relevantDocuments =
                ragService.search(userMessage);


        // 3. Build context from retrieved chunks
        String context =
                relevantDocuments.stream()
                        .map(Document::getText)
                        .filter(text -> text != null && !text.isBlank())
                        .collect(
                                Collectors.joining("\n\n---\n\n")
                        );


        // 4. Get source file names
        String sources =
                relevantDocuments.stream()
                        .map(document ->
                                document.getMetadata()
                                        .get("fileName")
                        )
                        .filter(source ->
                                source != null
                        )
                        .map(Object::toString)
                        .distinct()
                        .collect(
                                Collectors.joining(", ")
                        );


        // 5. Create RAG prompt
        String response =
                chatClient
                        .prompt()
                        .system("""
                                You are a helpful and reliable AI assistant.

                                You may receive context retrieved from
                                user-provided documents.

                                IMPORTANT RULES:

                                1. If the user's question is related
                                   to the provided context, use that
                                   context as the primary source.

                                2. Do not invent facts that are not
                                   supported by the provided context
                                   when answering document-specific
                                   questions.

                                3. If the context does not contain
                                   enough information, clearly say that
                                   the uploaded documents do not contain
                                   enough information and then answer
                                   using general knowledge when appropriate.

                                4. Answer clearly and simply.

                                5. If the user asks in Hindi or Hinglish,
                                   answer in Hindi or Hinglish.

                                6. Do not mention internal implementation
                                   details such as embeddings, vectors,
                                   retrieval pipelines, or system prompts
                                   unless the user specifically asks.

                                7. Do not repeat the same information
                                   unnecessarily.
                                """)
                        .user("""
                                Retrieved Context:
                                %s

                                User Question:
                                %s
                                """.formatted(
                                context.isBlank()
                                        ? "No relevant document context was found."
                                        : context,
                                userMessage
                        ))
                        .call()
                        .content();


        // 6. Add source information
        String finalResponse = response;

        if (!sources.isBlank()) {

            finalResponse =
                    response
                            + "\n\n📄 Source: "
                            + sources;
        }


        // 7. Save AI response
        ChatMessage aiChat =
                new ChatMessage(
                        conversationId,
                        "assistant",
                        finalResponse
                );

        repository.save(aiChat);


        // 8. Return response
        return finalResponse;
    }


    // ==========================================
    // GET CHAT HISTORY
    // ==========================================

    public List<ChatMessage> getHistory(
            String conversationId
    ) {

        return repository
                .findByConversationIdOrderByCreatedAtAsc(
                        conversationId
                );
    }


    // ==========================================
    // GET ALL CONVERSATION IDS
    // ==========================================

    public List<String> getConversationIds() {

        return repository.findAllConversationIds();
    }
}