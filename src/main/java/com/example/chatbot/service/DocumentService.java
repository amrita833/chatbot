package com.example.chatbot.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    // Uploaded files for the current application run
    private final Set<String> uploadedFiles = new HashSet<>();

    // Maximum file size = 10 MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public String processDocument(MultipartFile file) throws IOException {

        // ==========================================
        // 1. CHECK FILE
        // ==========================================

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a file."
            );
        }

        // ==========================================
        // 2. CHECK FILE SIZE
        // ==========================================

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must be less than 10 MB."
            );
        }

        // ==========================================
        // 3. GET AND CLEAN FILE NAME
        // ==========================================

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid file name."
            );
        }

        // Clean the file name to prevent path manipulation
        final String filename = Path.of(originalFilename)
                .getFileName()
                .toString();

        final String lowerName = filename.toLowerCase();

        // ==========================================
        // 4. CHECK FILE TYPE
        // ==========================================

        boolean isTxt = lowerName.endsWith(".txt");
        boolean isPdf = lowerName.endsWith(".pdf");

        if (!isTxt && !isPdf) {
            throw new IllegalArgumentException(
                    "Only PDF and TXT files are supported."
            );
        }

        // ==========================================
        // 5. DUPLICATE CHECK
        // ==========================================

        if (uploadedFiles.contains(filename)) {
            return "This document is already uploaded.";
        }

        // ==========================================
        // 6. READ DOCUMENT
        // ==========================================

        List<Document> documents = new ArrayList<>();

        // ==========================================
        // TXT FILE
        // ==========================================

        if (isTxt) {

            String text = new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );

            if (text.isBlank()) {
                throw new IllegalArgumentException(
                        "The uploaded TXT file is empty."
                );
            }

            Document document = Document.builder()
                    .text(text)
                    .metadata("source", filename)
                    .metadata("fileName", filename)
                    .metadata("fileType", "txt")
                    .build();

            documents.add(document);
        }

        // ==========================================
        // PDF FILE
        // ==========================================

        else {

            Path tempFile = Files.createTempFile(
                    "rag-upload-",
                    ".pdf"
            );

            try {

                Files.write(
                        tempFile,
                        file.getBytes()
                );

                FileSystemResource resource =
                        new FileSystemResource(
                                tempFile.toFile()
                        );

                PagePdfDocumentReader pdfReader =
                        new PagePdfDocumentReader(resource);

                documents = pdfReader.read();

                if (documents.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Could not extract text from this PDF."
                    );
                }

                // Add metadata to every PDF page
                documents = documents.stream()
                        .map(document ->
                                Document.builder()
                                        .text(document.getText())
                                        .metadata("source", filename)
                                        .metadata("fileName", filename)
                                        .metadata("fileType", "pdf")
                                        .build()
                        )
                        .toList();

            } finally {

                Files.deleteIfExists(tempFile);
            }
        }

        // ==========================================
        // 7. SPLIT INTO CHUNKS
        // ==========================================

        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(800)
                        .withMinChunkSizeChars(350)
                        .withMinChunkLengthToEmbed(10)
                        .withMaxNumChunks(10000)
                        .withKeepSeparator(true)
                        .build();

        List<Document> chunks =
                splitter.apply(documents);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No usable text was found in the document."
            );
        }

        // ==========================================
        // 8. ADD TO VECTOR STORE
        // ==========================================

        vectorStore.add(chunks);

        // ==========================================
        // 9. MARK FILE AS UPLOADED
        // ==========================================

        uploadedFiles.add(filename);

        // ==========================================
        // 10. SUCCESS RESPONSE
        // ==========================================

        return "Document uploaded successfully. "
                + chunks.size()
                + " chunks added to RAG.";
    }
}