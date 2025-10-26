# Java LLM Core Abstraction Framework

A comprehensive Java framework for developing Large Language Model (LLM) applications. This framework provides a unified interface for integrating with different LLM providers (OpenAI, Anthropic, Azure, etc.) and supports multiple model types including chat, embeddings, and image generation.

## Features

- **Unified Model Abstraction**: Single interface to work with different LLM providers
- **Multiple Model Types**: Support for Chat, Embedding, and Image models
- **Streaming Support**: Built-in support for streaming responses
- **Prompt Management**: Template-based prompt management with variable substitution
- **Multi-modal Content**: Support for text, images, audio, and video content
- **Output Parsing**: Extensible output parsers for structured data extraction
- **Conversation Memory**: Context management for multi-turn conversations
- **Function Calling**: Support for tool execution and function orchestration
- **Observability**: Built-in monitoring, metrics collection, and cost calculation
- **Retry & Exception Handling**: Robust error handling with configurable retry strategies

## Project Structure

```
src/main/java/com/cto/llm/core/
├── model/                      # Core model abstractions
│   ├── Model.java             # Base model interface
│   ├── ChatModel.java         # Chat model interface
│   ├── EmbeddingModel.java    # Embedding model interface
│   ├── ImageModel.java        # Image model interface
│   ├── request/               # Request abstractions
│   └── response/              # Response abstractions
├── result/                     # Result and metadata interfaces
│   ├── Result.java
│   ├── ResultMetadata.java
│   └── GenerationInfo.java
├── options/                    # Model options and configuration
│   └── ModelOptions.java
├── prompt/                     # Prompt management
│   ├── Prompt.java
│   └── PromptTemplate.java
├── message/                    # Message abstractions
│   ├── Message.java
│   ├── MessageRole.java
│   ├── MessageContent.java
│   └── MessageContentType.java
├── streaming/                  # Streaming support
│   └── StreamHandler.java
├── output/                     # Output parsing
│   └── OutputParser.java
├── client/                     # Model client abstraction
│   └── ModelClient.java
├── registry/                   # Model registry
│   └── ModelRegistry.java
├── conversation/              # Conversation management
│   └── ConversationMemory.java
├── function/                   # Function calling support
│   ├── FunctionCall.java
│   └── ToolExecutor.java
├── observability/             # Monitoring and metrics
│   ├── ModelObserver.java
│   ├── ObservabilityData.java
│   └── CostCalculator.java
├── exception/                  # Exception handling
│   ├── ModelException.java
│   ├── RateLimitException.java
│   ├── AuthException.java
│   └── TimeoutException.java
└── retry/                      # Retry strategies
    └── RetryStrategy.java
```

## Core Concepts

### 1. Model Interface

The `Model` interface is the foundation of the framework, providing two main methods:

```java
public interface Model<Req extends ModelRequest, Res extends ModelResponse> {
    Res call(Req request);
    void stream(Req request, StreamHandler<Res> streamHandler);
}
```

### 2. Request and Response

All model interactions use strongly-typed request and response objects:

- `ModelRequest`: Base interface for all requests, containing instructions and options
- `ModelResponse`: Base interface for all responses, containing result and metadata

### 3. Specific Model Types

#### ChatModel
For conversational AI models:
```java
public interface ChatModel extends Model<ChatModelRequest, ChatModelResponse> {}
```

#### EmbeddingModel
For text embedding models:
```java
public interface EmbeddingModel extends Model<EmbeddingModelRequest, EmbeddingModelResponse> {}
```

#### ImageModel
For image generation models:
```java
public interface ImageModel extends Model<ImageModelRequest, ImageModelResponse> {}
```

### 4. Prompt Management

Use `Prompt` and `PromptTemplate` interfaces for managing and rendering prompts:

```java
public interface Prompt {
    String render();
    String render(Map<String, Object> variables);
    String getTemplate();
}
```

### 5. Streaming Support

The `StreamHandler` interface provides callbacks for streaming responses:

```java
public interface StreamHandler<T> {
    void onStart(ModelRequest request);
    void onChunk(T chunk);
    void onComplete(ModelResponse response);
    void onError(ModelRequest request, Throwable throwable);
}
```

### 6. Output Processing

Parse model outputs into structured data:

```java
public interface OutputParser<T> {
    T parse(String output);
    String getFormatInstructions();
}
```

### 7. Conversation Memory

Manage conversation history and context:

```java
public interface ConversationMemory {
    void append(String conversationId, Message message);
    List<Message> getHistory(String conversationId);
    void clear(String conversationId);
    int getTokenLimit();
}
```

### 8. Function Calling

Support for tool execution and function orchestration:

```java
public interface FunctionCall {
    String getName();
    String getDescription();
    Map<String, Object> getParameters();
    Object execute(Map<String, Object> args);
}
```

### 9. Observability

Monitor and track model usage:

```java
public interface ModelObserver {
    void onRequest(ModelRequest request);
    void onResponse(ModelResponse response);
    void onError(ModelRequest request, Throwable throwable);
    ObservabilityData collectMetrics();
}
```

### 10. Exception Handling and Retry

Robust error handling with specific exception types:

- `ModelException`: Base exception class
- `RateLimitException`: Rate limit errors
- `AuthException`: Authentication errors
- `TimeoutException`: Timeout errors

Configurable retry strategies:

```java
public interface RetryStrategy {
    boolean shouldRetry(ModelRequest request, ModelException exception, int attempt);
    Duration getNextDelay(int attempt);
}
```

## Usage Example

```java
// Create a chat model instance (implementation specific)
ChatModel model = new OpenAIChatModel("gpt-4");

// Create a request
ChatModelRequest request = ChatModelRequest.builder()
    .messages(List.of(
        Message.of(MessageRole.USER, "Hello, how are you?")
    ))
    .options(ModelOptions.builder()
        .temperature(0.7)
        .maxTokens(100)
        .build())
    .build();

// Simple call
ChatModelResponse response = model.call(request);
System.out.println(response.getResult().getOutput());

// Streaming call
model.stream(request, new StreamHandler<ChatModelResponse>() {
    @Override
    public void onStart(ModelRequest request) {
        System.out.println("Stream started");
    }
    
    @Override
    public void onChunk(ChatModelResponse chunk) {
        System.out.print(chunk.getResult().getOutput());
    }
    
    @Override
    public void onComplete(ModelResponse response) {
        System.out.println("\nStream completed");
    }
    
    @Override
    public void onError(ModelRequest request, Throwable throwable) {
        System.err.println("Error: " + throwable.getMessage());
    }
});
```

## Requirements

- Java 11 or higher
- Maven 3.6+

## Building the Project

```bash
mvn clean install
```

## License

This project is part of the CTO.new platform.

## Contributing

Contributions are welcome! Please ensure all tests pass before submitting a pull request.
