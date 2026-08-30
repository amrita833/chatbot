package com.example.chatbot.loader;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Configuration
public class DocumentLoader {

    @Bean
    public List<Document> loadDocuments(
            VectorStore vectorStore) throws IOException {

        // 1. Read knowledge file
        String text = Files.readString(
                Path.of(
                        "src/main/resources/documents/knowledge.txt"
                )
        );

        // 2. Create document
        Document document = Document.builder()
                .text(text)
                .metadata(
                        "source",
                        "knowledge.txt"
                )
                .build();

        // 3. Split document into chunks
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(800)
                        .withMinChunkSizeChars(350)
                        .withMinChunkLengthToEmbed(10)
                        .withMaxNumChunks(10000)
                        .withKeepSeparator(true)
                        .build();

        List<Document> chunks =
                splitter.apply(
                        List.of(document)
                );

        // 4. Store chunks in VectorStore
        vectorStore.add(chunks);

        System.out.println(
                "RAG: Added " +
                        chunks.size() +
                        " document chunks to VectorStore."
        );

        return chunks;
    }
}