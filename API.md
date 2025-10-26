# API Reference

Complete API reference for the Java LLM Core Abstraction Framework.

## Core Model Interfaces

### Model<Req, Res>

Base interface for all LLM models.

**Type Parameters:**
- `Req extends ModelRequest` - Request type
- `Res extends ModelResponse` - Response type

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `call(Req request)` | `Res` | Executes a synchronous model call |
| `stream(Req request, StreamHandler<Res> handler)` | `void` | Executes a streaming model call |

### ChatModel

Interface for chat/conversational models.

**Extends:** `Model<ChatModelRequest, ChatModelResponse>`

### EmbeddingModel

Interface for text embedding models.

**Extends:** `Model<EmbeddingModelRequest, EmbeddingModelResponse>`

### ImageModel

Interface for image generation models.

**Extends:** `Model<ImageModelRequest, ImageModelResponse>`

## Request Interfaces

### ModelRequest

Base interface for all model requests.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getInstruction()` | `Instruction` | Gets the instruction for the model |
| `getOptions()` | `ModelOptions` | Gets the model options |

### ChatModelRequest

Request interface for chat models.

**Extends:** `ModelRequest`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getMessages()` | `List<Message>` | Gets the conversation messages |

### EmbeddingModelRequest

Request interface for embedding models.

**Extends:** `ModelRequest`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getTexts()` | `List<String>` | Gets the texts to embed |

### ImageModelRequest

Request interface for image generation models.

**Extends:** `ModelRequest`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getPromptContents()` | `List<MessageContent>` | Gets the prompt contents |

## Response Interfaces

### ModelResponse

Base interface for all model responses.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getResult()` | `Result` | Gets the result of the model call |
| `getMetadata()` | `ResultMetadata` | Gets the metadata of the response |

### ChatModelResponse

Response interface for chat models.

**Extends:** `ModelResponse`

### EmbeddingModelResponse

Response interface for embedding models.

**Extends:** `ModelResponse`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getEmbeddings()` | `List<float[]>` | Gets the generated embeddings |

### ImageModelResponse

Response interface for image generation models.

**Extends:** `ModelResponse`

## Result Interfaces

### Result

Interface representing the output of a model.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getOutput()` | `Object` | Gets the raw output |
| `getGenerationInfo()` | `GenerationInfo` | Gets generation information |
| `getResultType()` | `ResultType` | Gets the type of result |
| `getContents()` | `Optional<List<ResultContent>>` | Gets multimodal contents |

### ResultMetadata

Interface containing metadata about the model response.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getPromptTokens()` | `Long` | Gets the number of prompt tokens |
| `getCompletionTokens()` | `Long` | Gets the number of completion tokens |
| `getTotalTokens()` | `Long` | Gets the total number of tokens |
| `getDuration()` | `Duration` | Gets the duration of the call |
| `getModelVersion()` | `String` | Gets the model version |
| `getTokenUsage()` | `Optional<TokenUsage>` | Gets detailed token usage |
| `getAdditionalMetadata()` | `Map<String, Object>` | Gets additional metadata |

### GenerationInfo

Interface containing information about the generation process.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getFinishReason()` | `Optional<String>` | Gets the reason generation finished |
| `getStopSequence()` | `Optional<String>` | Gets the stop sequence if used |
| `getStartedAt()` | `Optional<Instant>` | Gets the start time |
| `getCompletedAt()` | `Optional<Instant>` | Gets the completion time |
| `getAdditionalDetails()` | `Map<String, Object>` | Gets additional details |

## Options Interface

### ModelOptions

Interface for model configuration options.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getTemperature()` | `Double` | Gets the temperature setting |
| `getTopP()` | `Double` | Gets the top-p setting |
| `getMaxTokens()` | `Integer` | Gets the maximum tokens |
| `getAdditionalOptions()` | `Map<String, Object>` | Gets additional options |

## Message Interfaces

### Message

Interface representing a conversation message.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getRole()` | `MessageRole` | Gets the message role |
| `getContent()` | `Object` | Gets the message content |
| `getContentParts()` | `Optional<List<MessageContent>>` | Gets multimodal content parts |
| `getMetadata()` | `Map<String, Object>` | Gets message metadata |

### MessageRole

Enumeration of message roles.

**Values:**
- `SYSTEM` - System message
- `USER` - User message
- `ASSISTANT` - Assistant message
- `TOOL` - Tool message
- `FUNCTION` - Function message

### MessageContent

Interface for multimodal message content.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getType()` | `MessageContentType` | Gets the content type |
| `getData()` | `Object` | Gets the content data |
| `getMimeType()` | `String` | Gets the MIME type |
| `getMetadata()` | `Map<String, Object>` | Gets content metadata |

### MessageContentType

Enumeration of content types.

**Values:**
- `TEXT` - Text content
- `IMAGE` - Image content
- `AUDIO` - Audio content
- `VIDEO` - Video content

## Streaming Interface

### StreamHandler<T>

Interface for handling streaming responses.

**Type Parameters:**
- `T` - Response type

**Methods:**

| Method | Parameters | Description |
|--------|------------|-------------|
| `onStart(ModelRequest)` | `request` | Called when streaming starts |
| `onChunk(T)` | `chunk` | Called for each response chunk |
| `onComplete(ModelResponse)` | `response` | Called when streaming completes |
| `onError(ModelRequest, Throwable)` | `request, throwable` | Called on error |

## Prompt Interfaces

### Prompt

Interface for prompt templates.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `render()` | `String` | Renders the prompt |
| `render(Map<String, Object>)` | `String` | Renders with variables |
| `getTemplate()` | `String` | Gets the template string |

### PromptTemplate

Extended prompt interface.

**Extends:** `Prompt`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | Gets the template name |
| `getFormat()` | `String` | Gets the template format |

## Client Interfaces

### ModelClient<Req, Res>

Interface for model client implementations.

**Type Parameters:**
- `Req extends ModelRequest`
- `Res extends ModelResponse`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `execute(Req)` | `Res` | Executes a request |
| `executeStream(Req, StreamHandler<Res>)` | `void` | Executes a streaming request |
| `addObserver(ModelObserver)` | `void` | Adds an observer |
| `removeObserver(ModelObserver)` | `void` | Removes an observer |
| `setRetryStrategy(RetryStrategy)` | `void` | Sets retry strategy |
| `getRetryStrategy()` | `RetryStrategy` | Gets retry strategy |
| `getConfig()` | `ClientConfig` | Gets client configuration |
| `close()` | `void` | Closes the client |

### ClientConfig

Interface for client configuration.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getApiKey()` | `String` | Gets the API key |
| `getBaseUrl()` | `String` | Gets the base URL |
| `getTimeout()` | `Duration` | Gets the timeout |
| `getMaxRetries()` | `int` | Gets max retry attempts |
| `getModelName()` | `String` | Gets the model name |

### ModelAdapter<Req, Res>

Interface for provider adapters.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `toProviderRequest(Req)` | `Object` | Converts to provider format |
| `fromProviderResponse(Object)` | `Res` | Converts from provider format |
| `getProviderName()` | `String` | Gets the provider name |

## Registry Interfaces

### ModelRegistry

Interface for model registry.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `register(String, Model)` | `void` | Registers a model |
| `register(String, Model, ModelRegistration)` | `void` | Registers with metadata |
| `get(String)` | `Optional<Model>` | Gets a model by name |
| `unregister(String)` | `void` | Unregisters a model |
| `listModels()` | `List<String>` | Lists all model names |
| `route(ModelRequest)` | `Optional<Model>` | Routes request to model |

### ModelRegistration

Interface for model registration metadata.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | Gets the model name |
| `getProvider()` | `String` | Gets the provider name |
| `getModelType()` | `String` | Gets the model type |
| `getMetadata()` | `Map<String, Object>` | Gets metadata |
| `getPriority()` | `int` | Gets priority |
| `isEnabled()` | `boolean` | Checks if enabled |

## Conversation Interfaces

### ConversationMemory

Interface for conversation history management.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `append(String, Message)` | `void` | Appends a message |
| `appendAll(String, List<Message>)` | `void` | Appends multiple messages |
| `getHistory(String)` | `List<Message>` | Gets full history |
| `getHistory(String, int)` | `List<Message>` | Gets limited history |
| `clear(String)` | `void` | Clears history |
| `getTokenLimit()` | `int` | Gets token limit |
| `setTokenLimit(int)` | `void` | Sets token limit |
| `getStorageStrategy()` | `StorageStrategy` | Gets storage strategy |
| `setStorageStrategy(StorageStrategy)` | `void` | Sets storage strategy |
| `getContextWindow(String, int, TokenCounter)` | `List<Message>` | Gets context window |

### StorageStrategy

Enumeration of storage strategies.

**Values:**
- `IN_MEMORY` - In-memory storage
- `PERSISTENT` - Persistent storage
- `HYBRID` - Hybrid storage

### TokenCounter

Interface for counting tokens.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `countTokens(List<Message>)` | `int` | Counts tokens in messages |

## Function Calling Interfaces

### FunctionCall

Interface representing a function call.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getSignature()` | `FunctionSignature` | Gets the function signature |
| `getArguments()` | `Map<String, Object>` | Gets the arguments |
| `getInvocationId()` | `String` | Gets the invocation ID |

### FunctionSignature

Interface defining function signature.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | Gets the function name |
| `getDescription()` | `String` | Gets the description |
| `getParameters()` | `List<FunctionParameter>` | Gets parameters |
| `getReturnType()` | `String` | Gets return type |

### FunctionParameter

Interface defining function parameter.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | Gets parameter name |
| `getType()` | `Class<?>` | Gets parameter type |
| `isRequired()` | `boolean` | Checks if required |
| `getDefaultValue()` | `Object` | Gets default value |
| `getDescription()` | `String` | Gets description |

### Tool

Interface representing a tool.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | Gets tool name |
| `getDescription()` | `String` | Gets description |
| `getFunction()` | `FunctionCall` | Gets function |

### ToolExecutor

Interface for executing tools.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `execute(FunctionCall)` | `Object` | Executes a function |
| `executeChain(List<FunctionCall>)` | `Object` | Executes a chain |
| `registerTool(Tool)` | `void` | Registers a tool |
| `unregisterTool(String)` | `void` | Unregisters a tool |
| `getAvailableTools()` | `List<Tool>` | Gets available tools |

## Observability Interfaces

### ModelObserver

Interface for observing model calls.

**Methods:**

| Method | Parameters | Description |
|--------|------------|-------------|
| `onRequest(ModelRequest)` | `request` | Called on request |
| `onRequest(ModelRequest, TraceContext)` | `request, context` | Called on request with trace |
| `onResponse(ModelResponse)` | `response` | Called on response |
| `onResponse(ModelResponse, TraceContext)` | `response, context` | Called on response with trace |
| `onError(ModelRequest, Throwable)` | `request, throwable` | Called on error |
| `onError(ModelRequest, Throwable, TraceContext)` | `request, throwable, context` | Called on error with trace |
| `collectMetrics()` | N/A | Returns `ObservabilityData` |

### TraceContext

Interface for distributed tracing context.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getTraceId()` | `String` | Gets trace ID |
| `getParentId()` | `Optional<String>` | Gets parent ID |
| `getAttributes()` | `Map<String, String>` | Gets attributes |

### CostCalculator

Interface for calculating costs.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `calculate(ResultMetadata)` | `double` | Calculates cost |
| `getPromptCostPerToken()` | `double` | Gets prompt cost |
| `getCompletionCostPerToken()` | `double` | Gets completion cost |
| `getCurrency()` | `String` | Gets currency |
| `getModelName()` | `String` | Gets model name |

## Exception Classes

### ModelException

Abstract base exception class.

**Constructors:**
- `ModelException(String modelName, String message)`
- `ModelException(String modelName, String message, Throwable cause)`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getModelName()` | `String` | Gets the model name |

### RateLimitException

Exception for rate limit errors.

**Extends:** `ModelException`

**Constructors:**
- `RateLimitException(String modelName, String message, long retryAfterMillis)`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getRetryAfterMillis()` | `long` | Gets retry delay |

### AuthException

Exception for authentication errors.

**Extends:** `ModelException`

### TimeoutException

Exception for timeout errors.

**Extends:** `ModelException`

**Constructors:**
- `TimeoutException(String modelName, String message, long timeoutMillis)`

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getTimeoutMillis()` | `long` | Gets timeout duration |

### InvalidRequestException

Exception for invalid requests.

**Extends:** `ModelException`

## Retry Interfaces

### RetryStrategy

Interface for retry strategies.

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `shouldRetry(ModelRequest, ModelException, int)` | `boolean` | Determines if should retry |
| `getNextDelay(int)` | `Duration` | Gets next retry delay |
| `getMaxAttempts()` | `int` | Gets max attempts |
| `getPolicy()` | `RetryPolicy` | Gets retry policy |

### RetryPolicy

Enumeration of retry policies.

**Values:**
- `NONE` - No retry
- `FIXED_INTERVAL` - Fixed interval retry
- `EXPONENTIAL_BACKOFF` - Exponential backoff
- `CUSTOM` - Custom policy

## Output Parser Interface

### OutputParser<T>

Interface for parsing model outputs.

**Type Parameters:**
- `T` - Parsed output type

**Methods:**

| Method | Return Type | Description |
|--------|-------------|-------------|
| `parse(Result)` | `T` | Parses result |
| `supportsFormat(String)` | `boolean` | Checks format support |
| `getFormatInstructions()` | `String` | Gets format instructions |
