package com.example.chatbot.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private final VectorStore vectorStore;

    public RagService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> search(String question) {

        SearchRequest request =
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.30)
                        .build();

        return vectorStore.similaritySearch(request);
    }
}