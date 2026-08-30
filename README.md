# AI Chatbot
## Overview

This project is an AI-powered chatbot built using Spring Boot, Google Gemini, MySQL, and Retrieval-Augmented Generation (RAG).

The chatbot can answer general questions, maintain chat history, and answer questions from uploaded PDF or TXT documents.
## Features

- AI chatbot using Google Gemini
- RAG-based document question answering
- PDF and TXT document upload
- Document chunking and embeddings
- Vector similarity search
- MySQL-based chat history
- New Chat and Previous Chats
- File type and file size validation
- Duplicate document handling
## Tech Stack

- Java
- Spring Boot
- Spring AI
- Google Gemini
- MySQL
- JPA / Hibernate
- HTML
- CSS
- JavaScript
- Maven
## RAG Architecture

The document-based question answering flow works as follows:

User uploads a PDF or TXT document.

1. Document content is extracted.
2. The document is split into smaller chunks.
3. Embeddings are generated for the chunks.
4. The embeddings are stored in the vector store.
5. The user's question is converted into a semantic search query.
6. Relevant document chunks are retrieved using similarity search.
7. The retrieved context is sent to Google Gemini.
8. Gemini generates the final answer using the retrieved context.
9. The chat response is stored in MySQL.
## API Endpoints

### Chat

GET `/chat`

Parameters:
- `message`
- `conversationId`

Used to send a message to the chatbot.

### Chat History

GET `/history`

Parameter:
- `conversationId`

Used to retrieve messages from a conversation.

### Conversations

GET `/conversations`

Used to retrieve available conversation IDs.

### Document Upload

POST `/documents/upload`

Used to upload PDF or TXT documents for RAG processing.
## How to Run

### Prerequisites

- Java 21
- Maven
- MySQL
- Google Gemini API Key

### Setup

1. Clone the repository.
2. Create a MySQL database named `chatbot_db`.
3. Configure database credentials in `application.properties`.
4. Add your Google Gemini API key.
5. Build the project using Maven.

### Run

Use the following command:

```bash
./mvnw spring-boot:run
## How to Run

### Prerequisites

- Java 21
- Maven
- MySQL
- Google Gemini API Key
### Setup

1. Clone the repository.
2. Create a MySQL database named `chatbot_db`.
3. Configure database credentials in `application.properties`.
4. Add your Google Gemini API key.
### Build and Run

Build the project using Maven:

```bat
mvnw.cmd clean package -DskipTests

## Security

Do not commit your real API keys or database passwords to GitHub.

Use `application.properties.example` as a template and keep your actual `application.properties` file private.