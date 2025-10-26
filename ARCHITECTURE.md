# Java LLM Core Abstraction Framework - Architecture

## Overview

This document describes the architecture and design principles of the Java LLM Core Abstraction Framework. The framework provides a unified interface for building LLM-powered applications that work across multiple providers and model types.

## Design Principles

1. **Provider Agnostic**: Single abstraction layer that works with any LLM provider
2. **Type Safety**: Strong typing with generics for compile-time safety
3. **Extensibility**: Easy to extend with new model types and providers
4. **Observability**: Built-in support for monitoring and metrics
5. **Resilience**: Robust error handling and retry mechanisms
6. **Streaming First**: Native support for both sync and streaming APIs

## Core Architecture

### Layer 1: Model Abstraction

The base `Model` interface defines the contract for all LLM interactions:

```java
Model<Req extends ModelRequest, Res extends ModelResponse>
├── call(Req): Res          // Synchronous call
└── stream(Req, Handler)    // Streaming call
```

**Specialized Models:**
- `ChatModel`: Conversational AI (GPT, Claude, etc.)
- `EmbeddingModel`: Text embeddings for semantic search
- `ImageModel`: Image generation (DALL-E, Stable Diffusion, etc.)

### Layer 2: Request/Response Protocol

All interactions follow a structured request-response pattern:

```
ModelRequest                    ModelResponse
├── Instruction                 ├── Result
│   ├── Type                   │   ├── Output
│   └── Payload                │   ├── ResultType
└── ModelOptions               │   └── Contents (multimodal)
    ├── Temperature            └── ResultMetadata
    ├── TopP                       ├── TokenUsage
    ├── MaxTokens                  ├── Duration
    └── Custom Options             └── ModelVersion
```

### Layer 3: Model-Specific Extensions

#### Chat Model Flow
```
ChatModelRequest → Messages → ChatModel → ChatModelResponse
    ├── List<Message>
    │   ├── Role (System/User/Assistant)
    │   └── Content (Text/Image/Multimodal)
    └── Options
```

#### Embedding Model Flow
```
EmbeddingModelRequest → Texts → EmbeddingModel → EmbeddingModelResponse
    ├── List<String>                                 ├── List<float[]>
    └── Options                                      └── Metadata
```

#### Image Model Flow
```
ImageModelRequest → Prompts → ImageModel → ImageModelResponse
    ├── List<MessageContent>                    ├── Images
    └── Options                                 └── Metadata
```

### Layer 4: Client and Adapter Layer

The client layer handles provider-specific implementations:

```
ModelClient<Req, Res>
├── execute(request): response
├── executeStream(request, handler)
├── addObserver(observer)
├── setRetryStrategy(strategy)
└── getConfig(): ClientConfig

ModelAdapter<Req, Res>
├── toProviderRequest(modelRequest): providerRequest
├── fromProviderResponse(providerResponse): modelResponse
└── getProviderName(): String
```

### Layer 5: Registry and Routing

The registry manages multiple model instances:

```
ModelRegistry
├── register(name, model, registration)
├── get(name): Optional<Model>
├── unregister(name)
├── listModels(): List<String>
└── route(request): Optional<Model>
```

## Feature Modules

### Prompt Management

```
Prompt
├── render(): String
├── render(variables): String
└── getTemplate(): String

PromptTemplate extends Prompt
├── getName(): String
└── getFormat(): String
```

**Use Cases:**
- Template-based prompt construction
- Variable substitution
- Multi-language support
- Format validation

### Streaming Support

```
StreamHandler<T>
├── onStart(request)
├── onChunk(chunk)
├── onComplete(response)
└── onError(request, throwable)
```

**Benefits:**
- Real-time response streaming
- Lower perceived latency
- Progressive rendering
- Cancellation support

### Output Processing

```
OutputParser<T>
├── parse(output): T
└── getFormatInstructions(): String
```

**Supported Formats:**
- JSON
- XML
- CSV
- Custom formats

### Conversation Memory

```
ConversationMemory
├── append(conversationId, message)
├── getHistory(conversationId): List<Message>
├── getContextWindow(conversationId, tokenLimit, counter): List<Message>
├── clear(conversationId)
└── Storage Strategies:
    ├── IN_MEMORY
    ├── PERSISTENT
    └── HYBRID
```

**Features:**
- Token-aware context windows
- Multiple storage backends
- Conversation isolation
- History pruning

### Function Calling

```
FunctionSignature
├── getName()
├── getDescription()
├── getParameters(): List<FunctionParameter>
└── getReturnType()

FunctionCall
├── getSignature(): FunctionSignature
├── getArguments(): Map<String, Object>
└── getInvocationId()

ToolExecutor
├── execute(call): Object
├── executeChain(calls): Object
├── registerTool(tool)
└── getAvailableTools(): List<Tool>
```

**OpenAI Function Calling Compatible:**
- Define function schemas
- Auto-generate OpenAI function definitions
- Execute functions from model responses
- Chain multiple function calls

### Observability

```
ModelObserver
├── onRequest(request, context)
├── onResponse(response, context)
├── onError(request, throwable, context)
└── collectMetrics(): ObservabilityData

TraceContext
├── getTraceId()
├── getParentId()
└── getAttributes()

CostCalculator
├── calculate(metadata): double
├── getPromptCostPerToken(): double
├── getCompletionCostPerToken(): double
└── getCurrency(): String
```

**Capabilities:**
- Distributed tracing
- Metrics collection
- Cost tracking
- Performance monitoring
- Error tracking

### Exception Handling

```
ModelException (abstract)
├── RateLimitException
├── AuthException
├── TimeoutException
└── InvalidRequestException
```

**Retry Strategy:**
```
RetryStrategy
├── shouldRetry(request, exception, attempt): boolean
├── getNextDelay(attempt): Duration
├── getMaxAttempts(): int
└── getPolicy(): RetryPolicy
    ├── NONE
    ├── FIXED_INTERVAL
    ├── EXPONENTIAL_BACKOFF
    └── CUSTOM
```

## Integration Patterns

### Pattern 1: Direct Model Usage

```java
ChatModel model = new OpenAIChatModel("gpt-4");
ChatModelResponse response = model.call(request);
```

### Pattern 2: Registry-Based Usage

```java
ModelRegistry registry = new DefaultModelRegistry();
registry.register("gpt-4", new OpenAIChatModel());
registry.register("claude", new AnthropicChatModel());

Optional<Model> model = registry.get("gpt-4");
```

### Pattern 3: Client-Based Usage

```java
ModelClient<ChatModelRequest, ChatModelResponse> client = 
    new OpenAIModelClient(config);
client.addObserver(new MetricsObserver());
client.setRetryStrategy(new ExponentialBackoffRetry());

ChatModelResponse response = client.execute(request);
```

### Pattern 4: Streaming Usage

```java
model.stream(request, new StreamHandler<ChatModelResponse>() {
    @Override
    public void onChunk(ChatModelResponse chunk) {
        System.out.print(chunk.getResult().getOutput());
    }
});
```

## Provider Implementation Guide

To implement a new provider (e.g., Anthropic, Azure OpenAI, etc.):

1. **Implement Model Interface**
   ```java
   public class AnthropicChatModel implements ChatModel {
       @Override
       public ChatModelResponse call(ChatModelRequest request) {
           // Convert request to Anthropic API format
           // Call Anthropic API
           // Convert response back to framework format
       }
   }
   ```

2. **Implement ModelAdapter**
   ```java
   public class AnthropicAdapter implements ModelAdapter<ChatModelRequest, ChatModelResponse> {
       @Override
       public Object toProviderRequest(ChatModelRequest request) {
           // Convert to Anthropic format
       }
       
       @Override
       public ChatModelResponse fromProviderResponse(Object response) {
           // Convert from Anthropic format
       }
   }
   ```

3. **Create ClientConfig**
   ```java
   ClientConfig config = AnthropicClientConfig.builder()
       .apiKey("...")
       .baseUrl("https://api.anthropic.com")
       .timeout(Duration.ofSeconds(30))
       .build();
   ```

4. **Register with Registry**
   ```java
   registry.register("claude-3", new AnthropicChatModel(), 
       ModelRegistration.builder()
           .provider("anthropic")
           .priority(1)
           .build());
   ```

## Extension Points

The framework is designed to be extended at multiple points:

1. **New Model Types**: Implement `Model<Req, Res>` interface
2. **Custom Options**: Extend `ModelOptions` with provider-specific options
3. **Output Parsers**: Implement `OutputParser<T>` for custom formats
4. **Storage Backends**: Implement `ConversationMemory` with custom storage
5. **Retry Strategies**: Implement `RetryStrategy` with custom logic
6. **Cost Calculators**: Implement `CostCalculator` for provider pricing
7. **Observers**: Implement `ModelObserver` for custom monitoring

## Thread Safety and Performance

- All interfaces are designed to be thread-safe
- Streaming uses Project Reactor for non-blocking I/O
- Registry uses concurrent collections for safe concurrent access
- Memory implementations should handle concurrent conversations

## Dependencies

- **Java 11+**: Minimum required version
- **Project Reactor 3.5+**: For reactive streaming support
- **SLF4J**: For logging (optional)

## Future Enhancements

1. **Automatic Provider Selection**: Based on cost, latency, availability
2. **Request Batching**: Optimize token usage across multiple requests
3. **Caching Layer**: Cache similar requests to reduce costs
4. **Fine-tuning Support**: Integration with model fine-tuning APIs
5. **Multi-modal Expansion**: Enhanced support for audio, video
6. **Agent Framework**: Higher-level abstractions for AI agents
