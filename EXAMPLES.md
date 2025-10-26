# Java LLM Core Framework - Usage Examples

This document provides comprehensive examples of how to use the Java LLM Core Abstraction Framework.

## Table of Contents

1. [Basic Chat Model Usage](#basic-chat-model-usage)
2. [Streaming Responses](#streaming-responses)
3. [Conversation Memory](#conversation-memory)
4. [Function Calling](#function-calling)
5. [Embedding Models](#embedding-models)
6. [Image Generation](#image-generation)
7. [Model Registry](#model-registry)
8. [Custom Retry Strategies](#custom-retry-strategies)
9. [Observability and Monitoring](#observability-and-monitoring)
10. [Output Parsing](#output-parsing)

## Basic Chat Model Usage

### Simple Synchronous Call

```java
import com.cto.llm.core.model.ChatModel;
import com.cto.llm.core.model.request.ChatModelRequest;
import com.cto.llm.core.model.response.ChatModelResponse;
import com.cto.llm.core.message.Message;
import com.cto.llm.core.message.MessageRole;
import com.cto.llm.core.options.ModelOptions;

public class BasicChatExample {
    public void simpleChat() {
        // Create a chat model (implementation specific)
        ChatModel model = createChatModel();
        
        // Create a request
        ChatModelRequest request = createRequest(
            Message.create(MessageRole.USER, "What is the capital of France?"),
            ModelOptions.builder()
                .temperature(0.7)
                .maxTokens(100)
                .build()
        );
        
        // Execute the request
        ChatModelResponse response = model.call(request);
        
        // Get the result
        String answer = (String) response.getResult().getOutput();
        System.out.println("Answer: " + answer);
        
        // Access metadata
        System.out.println("Tokens used: " + response.getMetadata().getTotalTokens());
        System.out.println("Duration: " + response.getMetadata().getDuration());
    }
}
```

### Multi-Turn Conversation

```java
public class MultiTurnConversation {
    public void conversation() {
        ChatModel model = createChatModel();
        
        List<Message> messages = new ArrayList<>();
        messages.add(Message.create(MessageRole.SYSTEM, "You are a helpful assistant."));
        messages.add(Message.create(MessageRole.USER, "What is machine learning?"));
        
        ChatModelRequest request1 = createRequest(messages);
        ChatModelResponse response1 = model.call(request1);
        
        // Add assistant response to conversation
        messages.add(Message.create(MessageRole.ASSISTANT, response1.getResult().getOutput()));
        
        // Continue the conversation
        messages.add(Message.create(MessageRole.USER, "Can you give me an example?"));
        
        ChatModelRequest request2 = createRequest(messages);
        ChatModelResponse response2 = model.call(request2);
        
        System.out.println(response2.getResult().getOutput());
    }
}
```

## Streaming Responses

### Basic Streaming

```java
import com.cto.llm.core.streaming.StreamHandler;
import com.cto.llm.core.model.request.ModelRequest;
import com.cto.llm.core.model.response.ModelResponse;

public class StreamingExample {
    public void streamChat() {
        ChatModel model = createChatModel();
        ChatModelRequest request = createRequest("Tell me a story");
        
        model.stream(request, new StreamHandler<ChatModelResponse>() {
            @Override
            public void onStart(ModelRequest request) {
                System.out.println("Streaming started...");
            }
            
            @Override
            public void onChunk(ChatModelResponse chunk) {
                String text = (String) chunk.getResult().getOutput();
                System.out.print(text);
            }
            
            @Override
            public void onComplete(ModelResponse response) {
                System.out.println("\n\nStreaming completed!");
                System.out.println("Total tokens: " + response.getMetadata().getTotalTokens());
            }
            
            @Override
            public void onError(ModelRequest request, Throwable throwable) {
                System.err.println("Error: " + throwable.getMessage());
            }
        });
    }
}
```

### Streaming with Custom Handler

```java
public class CustomStreamHandler implements StreamHandler<ChatModelResponse> {
    private final StringBuilder fullResponse = new StringBuilder();
    private final List<String> chunks = new ArrayList<>();
    
    @Override
    public void onStart(ModelRequest request) {
        System.out.println("Request started at: " + Instant.now());
    }
    
    @Override
    public void onChunk(ChatModelResponse chunk) {
        String text = (String) chunk.getResult().getOutput();
        fullResponse.append(text);
        chunks.add(text);
        
        // Update UI or process chunk
        updateUI(text);
    }
    
    @Override
    public void onComplete(ModelResponse response) {
        System.out.println("Full response: " + fullResponse.toString());
        System.out.println("Received " + chunks.size() + " chunks");
        
        // Save to database or cache
        saveResponse(fullResponse.toString(), response.getMetadata());
    }
    
    @Override
    public void onError(ModelRequest request, Throwable throwable) {
        // Handle error, retry, or notify user
        handleError(throwable);
    }
    
    private void updateUI(String text) { /* ... */ }
    private void saveResponse(String response, ResultMetadata metadata) { /* ... */ }
    private void handleError(Throwable throwable) { /* ... */ }
}
```

## Conversation Memory

### Using In-Memory Conversation Storage

```java
import com.cto.llm.core.conversation.ConversationMemory;
import com.cto.llm.core.conversation.StorageStrategy;

public class ConversationExample {
    private final ConversationMemory memory;
    private final ChatModel model;
    
    public ConversationExample(ConversationMemory memory, ChatModel model) {
        this.memory = memory;
        this.model = model;
        
        // Configure memory
        memory.setTokenLimit(4000);
        memory.setStorageStrategy(StorageStrategy.IN_MEMORY);
    }
    
    public void chat(String conversationId, String userMessage) {
        // Append user message to history
        Message userMsg = Message.create(MessageRole.USER, userMessage);
        memory.append(conversationId, userMsg);
        
        // Get conversation history
        List<Message> history = memory.getHistory(conversationId);
        
        // Create request with full history
        ChatModelRequest request = createRequest(history);
        ChatModelResponse response = model.call(request);
        
        // Append assistant response
        Message assistantMsg = Message.create(
            MessageRole.ASSISTANT, 
            response.getResult().getOutput()
        );
        memory.append(conversationId, assistantMsg);
        
        System.out.println("Response: " + response.getResult().getOutput());
    }
    
    public void clearHistory(String conversationId) {
        memory.clear(conversationId);
    }
}
```

### Token-Aware Context Window

```java
public class TokenAwareConversation {
    private final ConversationMemory memory;
    private final TokenCounter tokenCounter;
    
    public void chat(String conversationId, String userMessage) {
        Message userMsg = Message.create(MessageRole.USER, userMessage);
        memory.append(conversationId, userMsg);
        
        // Get context window within token limit
        List<Message> contextWindow = memory.getContextWindow(
            conversationId, 
            4000, 
            tokenCounter
        );
        
        ChatModelRequest request = createRequest(contextWindow);
        ChatModelResponse response = model.call(request);
        
        Message assistantMsg = Message.create(
            MessageRole.ASSISTANT,
            response.getResult().getOutput()
        );
        memory.append(conversationId, assistantMsg);
    }
}
```

## Function Calling

### Defining Functions

```java
public class WeatherFunction implements Tool {
    @Override
    public String getName() {
        return "get_weather";
    }
    
    @Override
    public String getDescription() {
        return "Get the current weather for a location";
    }
    
    @Override
    public FunctionCall getFunction() {
        return new FunctionCall() {
            @Override
            public FunctionSignature getSignature() {
                return FunctionSignature.builder()
                    .name("get_weather")
                    .description("Get the current weather")
                    .parameter(FunctionParameter.builder()
                        .name("location")
                        .type(String.class)
                        .required(true)
                        .description("The city name")
                        .build())
                    .parameter(FunctionParameter.builder()
                        .name("unit")
                        .type(String.class)
                        .required(false)
                        .defaultValue("celsius")
                        .build())
                    .returnType("WeatherInfo")
                    .build();
            }
            
            @Override
            public Map<String, Object> getArguments() {
                return new HashMap<>();
            }
            
            @Override
            public String getInvocationId() {
                return UUID.randomUUID().toString();
            }
        };
    }
}
```

### Executing Functions

```java
public class FunctionCallingExample {
    private final ToolExecutor executor;
    
    public FunctionCallingExample() {
        this.executor = createToolExecutor();
        
        // Register tools
        executor.registerTool(new WeatherFunction());
        executor.registerTool(new CalculatorFunction());
    }
    
    public void executeFunction() {
        // Model returns a function call
        ChatModelResponse response = model.call(request);
        
        // Extract function call from response
        FunctionCall call = extractFunctionCall(response);
        
        // Execute the function
        Object result = executor.execute(call);
        
        System.out.println("Function result: " + result);
    }
    
    public void executeFunctionChain() {
        List<FunctionCall> calls = List.of(
            createFunctionCall("get_weather", Map.of("location", "Paris")),
            createFunctionCall("format_temperature", Map.of("celsius", 20))
        );
        
        Object result = executor.executeChain(calls);
        System.out.println("Chain result: " + result);
    }
}
```

## Embedding Models

### Generate Embeddings

```java
import com.cto.llm.core.model.EmbeddingModel;
import com.cto.llm.core.embedding.EmbeddingModelRequest;
import com.cto.llm.core.embedding.EmbeddingModelResponse;

public class EmbeddingExample {
    public void generateEmbeddings() {
        EmbeddingModel model = createEmbeddingModel();
        
        List<String> texts = List.of(
            "The quick brown fox jumps over the lazy dog",
            "Machine learning is a subset of artificial intelligence",
            "Java is a popular programming language"
        );
        
        EmbeddingModelRequest request = EmbeddingModelRequest.builder()
            .texts(texts)
            .build();
        
        EmbeddingModelResponse response = model.call(request);
        
        List<float[]> embeddings = response.getEmbeddings();
        
        for (int i = 0; i < texts.size(); i++) {
            System.out.println("Text: " + texts.get(i));
            System.out.println("Embedding dimension: " + embeddings.get(i).length);
        }
    }
    
    public double cosineSimilarity(float[] embedding1, float[] embedding2) {
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += embedding1[i] * embedding1[i];
            norm2 += embedding2[i] * embedding2[i];
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
```

## Image Generation

```java
import com.cto.llm.core.model.ImageModel;
import com.cto.llm.core.image.ImageModelRequest;
import com.cto.llm.core.image.ImageModelResponse;

public class ImageGenerationExample {
    public void generateImage() {
        ImageModel model = createImageModel();
        
        ImageModelRequest request = ImageModelRequest.builder()
            .prompt("A beautiful sunset over mountains")
            .options(ModelOptions.builder()
                .addOption("size", "1024x1024")
                .addOption("quality", "hd")
                .build())
            .build();
        
        ImageModelResponse response = model.call(request);
        
        // Get image data
        Object imageData = response.getResult().getOutput();
        
        // Save or display image
        saveImage(imageData, "sunset.png");
    }
}
```

## Model Registry

### Registering Multiple Models

```java
import com.cto.llm.core.registry.ModelRegistry;
import com.cto.llm.core.registry.ModelRegistration;

public class RegistryExample {
    public void setupRegistry() {
        ModelRegistry registry = createRegistry();
        
        // Register OpenAI GPT-4
        registry.register("gpt-4", 
            new OpenAIChatModel("gpt-4"),
            ModelRegistration.builder()
                .provider("openai")
                .modelType("chat")
                .priority(1)
                .enabled(true)
                .build()
        );
        
        // Register Claude
        registry.register("claude-3", 
            new AnthropicChatModel("claude-3-opus"),
            ModelRegistration.builder()
                .provider("anthropic")
                .modelType("chat")
                .priority(2)
                .enabled(true)
                .build()
        );
        
        // List all models
        List<String> models = registry.listModels();
        System.out.println("Available models: " + models);
    }
    
    public void useRegistry() {
        ModelRegistry registry = getRegistry();
        
        // Get specific model
        Optional<Model> model = registry.get("gpt-4");
        if (model.isPresent()) {
            ChatModel chatModel = (ChatModel) model.get();
            ChatModelResponse response = chatModel.call(request);
        }
        
        // Route request to best available model
        Optional<Model> routedModel = registry.route(request);
    }
}
```

## Custom Retry Strategies

### Exponential Backoff Retry

```java
import com.cto.llm.core.retry.RetryStrategy;
import com.cto.llm.core.retry.RetryPolicy;

public class ExponentialBackoffRetry implements RetryStrategy {
    private final int maxAttempts;
    private final Duration initialDelay;
    private final double multiplier;
    
    public ExponentialBackoffRetry(int maxAttempts, Duration initialDelay, double multiplier) {
        this.maxAttempts = maxAttempts;
        this.initialDelay = initialDelay;
        this.multiplier = multiplier;
    }
    
    @Override
    public boolean shouldRetry(ModelRequest request, ModelException exception, int attempt) {
        if (attempt >= maxAttempts) {
            return false;
        }
        
        // Retry on rate limits and timeouts, but not on auth errors
        return exception instanceof RateLimitException || 
               exception instanceof TimeoutException;
    }
    
    @Override
    public Duration getNextDelay(int attempt) {
        long delayMillis = (long) (initialDelay.toMillis() * Math.pow(multiplier, attempt));
        return Duration.ofMillis(delayMillis);
    }
    
    @Override
    public int getMaxAttempts() {
        return maxAttempts;
    }
    
    @Override
    public RetryPolicy getPolicy() {
        return RetryPolicy.EXPONENTIAL_BACKOFF;
    }
}
```

### Using Retry Strategy

```java
public class RetryExample {
    public void useRetryStrategy() {
        RetryStrategy strategy = new ExponentialBackoffRetry(
            3,                              // max attempts
            Duration.ofSeconds(1),          // initial delay
            2.0                             // multiplier
        );
        
        ModelClient<ChatModelRequest, ChatModelResponse> client = createClient();
        client.setRetryStrategy(strategy);
        
        try {
            ChatModelResponse response = client.execute(request);
        } catch (ModelException e) {
            System.err.println("Failed after retries: " + e.getMessage());
        }
    }
}
```

## Observability and Monitoring

### Custom Observer

```java
import com.cto.llm.core.observability.ModelObserver;
import com.cto.llm.core.observability.TraceContext;

public class MetricsObserver implements ModelObserver {
    private final MetricsCollector metrics;
    
    @Override
    public void onRequest(ModelRequest request, TraceContext context) {
        metrics.incrementCounter("model.requests.total");
        metrics.recordTimer("model.request.start", context.getTraceId());
    }
    
    @Override
    public void onResponse(ModelResponse response, TraceContext context) {
        metrics.incrementCounter("model.responses.total");
        metrics.recordTimer("model.request.duration", context.getTraceId());
        
        // Record token usage
        metrics.recordGauge("model.tokens.prompt", 
            response.getMetadata().getPromptTokens());
        metrics.recordGauge("model.tokens.completion", 
            response.getMetadata().getCompletionTokens());
    }
    
    @Override
    public void onError(ModelRequest request, Throwable throwable, TraceContext context) {
        metrics.incrementCounter("model.errors.total");
        metrics.incrementCounter("model.errors." + throwable.getClass().getSimpleName());
    }
    
    @Override
    public ObservabilityData collectMetrics() {
        return metrics.snapshot();
    }
}
```

### Cost Calculation

```java
public class CostTrackingExample {
    private final CostCalculator calculator;
    
    public void trackCosts() {
        ChatModelResponse response = model.call(request);
        
        double cost = calculator.calculate(response.getMetadata());
        
        System.out.println("Request cost: " + cost + " " + calculator.getCurrency());
        System.out.println("Prompt cost per token: " + calculator.getPromptCostPerToken());
        System.out.println("Completion cost per token: " + calculator.getCompletionCostPerToken());
    }
}
```

## Output Parsing

### JSON Output Parser

```java
import com.cto.llm.core.output.OutputParser;

public class JsonOutputParser implements OutputParser<Map<String, Object>> {
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public Map<String, Object> parse(Result result) {
        String output = (String) result.getOutput();
        try {
            return objectMapper.readValue(output, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse JSON", e);
        }
    }
    
    @Override
    public boolean supportsFormat(String format) {
        return "json".equalsIgnoreCase(format);
    }
    
    @Override
    public String getFormatInstructions() {
        return "Please provide your response as a valid JSON object.";
    }
}
```

### Using Output Parser

```java
public class ParserExample {
    public void parseStructuredOutput() {
        ChatModel model = createChatModel();
        OutputParser<Map<String, Object>> parser = new JsonOutputParser();
        
        String prompt = "Extract the following information in JSON format: " +
                       "name, age, and occupation from this text: " +
                       "'John is a 30-year-old software engineer.'\n\n" +
                       parser.getFormatInstructions();
        
        ChatModelRequest request = createRequest(prompt);
        ChatModelResponse response = model.call(request);
        
        Map<String, Object> parsed = parser.parse(response.getResult());
        
        System.out.println("Name: " + parsed.get("name"));
        System.out.println("Age: " + parsed.get("age"));
        System.out.println("Occupation: " + parsed.get("occupation"));
    }
}
```

## Complete Application Example

```java
public class CompleteLLMApplication {
    private final ModelRegistry registry;
    private final ConversationMemory memory;
    private final ToolExecutor toolExecutor;
    private final ModelObserver observer;
    private final RetryStrategy retryStrategy;
    
    public CompleteLLMApplication() {
        // Initialize components
        this.registry = createRegistry();
        this.memory = createMemory();
        this.toolExecutor = createToolExecutor();
        this.observer = new MetricsObserver();
        this.retryStrategy = new ExponentialBackoffRetry(3, Duration.ofSeconds(1), 2.0);
        
        // Setup
        setupRegistry();
        registerTools();
    }
    
    public String chat(String conversationId, String userMessage) {
        try {
            // Append user message
            memory.append(conversationId, 
                Message.create(MessageRole.USER, userMessage));
            
            // Get model
            Optional<Model> modelOpt = registry.get("gpt-4");
            if (!modelOpt.isPresent()) {
                throw new RuntimeException("Model not found");
            }
            
            ChatModel model = (ChatModel) modelOpt.get();
            
            // Create request with conversation history
            List<Message> history = memory.getHistory(conversationId);
            ChatModelRequest request = createRequest(history);
            
            // Execute with observability
            observer.onRequest(request, createTraceContext());
            
            ChatModelResponse response;
            try {
                response = model.call(request);
                observer.onResponse(response, createTraceContext());
            } catch (ModelException e) {
                observer.onError(request, e, createTraceContext());
                throw e;
            }
            
            // Save assistant response
            String assistantMessage = (String) response.getResult().getOutput();
            memory.append(conversationId,
                Message.create(MessageRole.ASSISTANT, assistantMessage));
            
            return assistantMessage;
            
        } catch (Exception e) {
            System.err.println("Error in chat: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    
    private void setupRegistry() { /* ... */ }
    private void registerTools() { /* ... */ }
    private TraceContext createTraceContext() { /* ... */ }
}
```
