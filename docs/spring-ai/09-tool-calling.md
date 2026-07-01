# Module 09 — Tool Calling (Function Calling)

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand the tool calling mechanism and conversation flow
- Define tools using `@Tool` annotation and method-based approach
- Work with the `ToolCallback` API
- Implement dynamic tool discovery
- Build an agent that uses external API tools

---

## 2. What Is Tool Calling?

LLMs are frozen after training — they have no access to real-time data and cannot take actions. **Tool calling** (also known as function calling) lets the model request execution of client-side Java methods to:

- Fetch **real-time information** (weather, stock prices, database queries)
- **Take actions** (send emails, update records, call external APIs)
- **Compute** results the model can't do alone (precise math, complex search)

### 2.1 How It Works

```
┌──────────┐                                      ┌──────────┐
│  App     │  1. Send prompt + tool definitions    │  LLM     │
│          │ ──────────────────────────────────────→│          │
│          │                                      │          │
│          │  2. Model responds: "call tool X      │          │
│          │     with params {a: 1, b: 2}"        │          │
│          │ ←──────────────────────────────────────│          │
│          │                                      │          │
│  3. App  │  Execute tool X in Java               │          │
│  executes│  Result = X(a=1, b=2)                 │          │
│  tool    │                                      │          │
│          │  4. Send tool result back to model    │          │
│          │ ──────────────────────────────────────→│          │
│          │                                      │          │
│          │  5. Model generates final answer       │          │
│          │     using tool result as context      │          │
│          │ ←──────────────────────────────────────│          │
└──────────┘                                      └──────────┘
```

### 2.2 Key Concepts

| Term | Description |
|------|-------------|
| **Tool** | A Java method the model can choose to invoke |
| **Tool Definition** | Name + description + input parameter schema, sent to the model |
| **Tool Call** | The model's request to invoke a specific tool with specific arguments |
| **Tool Callback** | Spring AI's abstraction that executes a tool and returns the result |
| **Tool Context** | Optional additional context passed alongside tool arguments |

---

## 3. Defining Tools in Spring AI 2.0

Spring AI 2.0 introduced the `@Tool` annotation for declarative tool definition.

### 3.1 The `@Tool` Annotation

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

@Component
public class WeatherTools {

    @Tool(description = "Get the current weather for a given city")
    public String getWeather(
            @ToolParam(description = "The city name, e.g., 'Madrid'") String city
    ) {
        // Simulated weather service — in production, call a real API
        return switch (city.toLowerCase()) {
            case "madrid" -> "25°C, sunny, humidity 30%";
            case "london" -> "15°C, cloudy, humidity 70%";
            case "tokyo" -> "28°C, clear, humidity 50%";
            default -> "Weather data not available for " + city;
        };
    }
}
```

### 3.2 Registering Tools with ChatClient

```java
@Service
public class WeatherAgentService {

    private final ChatClient chatClient;
    private final WeatherTools weatherTools;

    public WeatherAgentService(ChatClient.Builder builder, WeatherTools weatherTools) {
        this.chatClient = builder.build();
        this.weatherTools = weatherTools;
    }

    public String ask(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .tools(weatherTools)       // register the tool bean
                .call()
                .content();
    }
}
```

The model can now decide whether to call the tool:

```java
String answer = weatherAgent.ask("What's the weather in Madrid?");
// Spring AI intercepts the tool call, executes getWeather("Madrid"),
// sends the result back to the model, and returns the final answer.
```

### 3.3 Multiple Tools

Register multiple tool beans simultaneously:

```java
@Component
public class TimeTools {

    @Tool(description = "Get the current date and time in ISO format")
    public String getCurrentTime() {
        return java.time.Instant.now().toString();
    }
}

// Register multiple
chatClient.prompt()
    .user("What time is it and what's the weather in Tokyo?")
    .tools(weatherTools, timeTools)
    .call()
    .content();
```

### 3.4 Returning Structured Data from Tools

Tools can return POJOs/records — Spring AI handles serialization to JSON for the model:

```java
record WeatherInfo(String city, double temperatureCelsius, String condition, int humidity) {}

@Tool(description = "Get structured weather data for a city")
public WeatherInfo getStructuredWeather(
        @ToolParam(description = "City name") String city
) {
    return new WeatherInfo(city, 25.0, "sunny", 30);
}
```

The model receives the JSON and can reason about its fields.

---

## 4. The ToolCallback API

Under the hood, `@Tool`-annotated methods are wrapped in `ToolCallback` instances. You can also create tools programmatically.

### 4.1 MethodToolCallback

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.method.MethodToolCallback;

ToolCallback callback = MethodToolCallback.builder()
    .toolDefinition(ToolDefinition.builder()
        .name("calculateSum")
        .description("Add two numbers and return the result")
        .inputSchema("""
            {
              "type": "object",
              "properties": {
                "a": {"type": "number", "description": "First number"},
                "b": {"type": "number", "description": "Second number"}
              },
              "required": ["a", "b"]
            }
            """)
        .build())
    .toolMethod(this.getClass().getMethod("calculateSum", double.class, double.class))
    .toolObject(this)
    .build();

public double calculateSum(double a, double b) {
    return a + b;
}
```

### 4.2 FunctionToolCallback (Functional Style)

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;

ToolCallback weatherCallback = FunctionToolCallback
    .builder("getWeather", (String city) -> getWeather(city))
    .description("Get the current weather for a given city")
    .inputType(String.class)
    .build();
```

---

## 5. Tool Context

You can pass additional context to a tool execution (e.g., user ID, locale):

```java
import org.springframework.ai.tool.ToolContext;

@Tool(description = "Get user profile")
public String getUserProfile(
    @ToolParam(description = "User ID") String userId,
    ToolContext context    // injected automatically
) {
    String requesterId = (String) context.getContext().get("requesterId");
    // Use requesterId for authorization checks
    return "Profile of " + userId + " (requested by " + requesterId + ")";
}
```

When calling:
```java
chatClient.prompt()
    .user("Show me the profile of user 42")
    .tools(userTools)
    .toolContext(Map.of("requesterId", "admin-1"))
    .call()
    .content();
```

---

## 6. The Tool Execution Conversation

Let's trace exactly what happens when the model calls a tool:

```
Step 1: User sends "What's the weather in Madrid?"
        App adds tool definitions to the request
        →  App sends to LLM

Step 2: LLM decides to call the tool
        LLM returns: { "tool": "getWeather", "args": { "city": "Madrid" } }
        ← LLM responds to App

Step 3: App identifies the tool by name
        App executes getWeather("Madrid") in Java
        Result: "25°C, sunny, humidity 30%"

Step 4: App sends the tool result back to the LLM
        →  App sends to LLM

Step 5: LLM generates the final answer using the tool result
        "The weather in Madrid is currently 25°C and sunny with 30% humidity."
        ← LLM responds to App

Step 6: App returns the final answer to the user
```

> Spring AI handles steps 2–4 automatically (the "tool call loop"). You only provide the tool method and register it.

### Multiple Tool Calls

The model may call multiple tools in a single turn or chain them across multiple turns:

```java
String answer = chatClient.prompt()
    .user("What's the weather in Madrid and what time is it?")
    .tools(weatherTools, timeTools)
    .call()
    .content();
// Model calls getWeather("Madrid") AND getCurrentTime(), then synthesizes both
```

---

## 7. Dynamic Tool Discovery

Spring AI 2.0 supports **dynamic tool discovery** — tools can be provided at runtime based on context, rather than being hard-coded.

### 7.1 Dynamic Tool Registration

```java
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbacks;

List<ToolCallback> dynamicTools = availableServices.stream()
    .map(service -> ToolCallbacks.from(service))
    .flatMap(List::stream)
    .toList();

String answer = chatClient.prompt()
    .user("Check the status of all services")
    .tools(dynamicTools)
    .call()
    .content();
```

### 7.2 ToolCallbackProvider

```java
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;

@Component
public class DynamicToolProvider implements ToolCallbackProvider {

    @Override
    public ToolCallback[] getToolCallbacks() {
        // Dynamically return tools based on runtime conditions
        if (isProductionEnvironment()) {
            return ToolCallbacks.from(productionTools);
        } else {
            return ToolCallbacks.from(mockTools);
        }
    }
}

// Register dynamically
chatClient.prompt()
    .user("...")
    .tools(dynamicToolProvider)
    .call()
    .content();
```

---

## 8. Building a Weather Agent — Full Example

```java
// ─── Tools ───
@Component
public class WeatherTools {

    @Tool(description = "Get current weather for a city")
    public String getWeather(@ToolParam(description = "City name") String city) {
        return callRealWeatherApi(city);  // delegates to a REST API
    }

    @Tool(description = "Get weather forecast for a city for the next N days")
    public String getForecast(
            @ToolParam(description = "City name") String city,
            @ToolParam(description = "Number of days (1-7)") int days
    ) {
        return callForecastApi(city, days);
    }

    private String callRealWeatherApi(String city) {
        // Use RestClient to call a real weather API
        return "25°C, sunny";
    }

    private String callForecastApi(String city, int days) {
        return "3-day forecast: sunny, cloudy, rainy";
    }
}

// ─── Service ───
@Service
public class WeatherAgentService {

    private final ChatClient chatClient;

    public WeatherAgentService(ChatClient.Builder builder, WeatherTools weatherTools) {
        this.chatClient = builder
                .defaultSystem("You are a weather assistant. " +
                        "Use available weather tools to answer questions. " +
                        "Be concise and informative.")
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .tools(WeatherTools.class)    // or inject the bean
                .call()
                .content();
    }
}

// ─── Controller ───
@RestController
@RequestMapping("/api/weather-agent")
public class WeatherAgentController {

    private final WeatherAgentService agent;

    public WeatherAgentController(WeatherAgentService agent) {
        this.agent = agent;
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody AgentRequest req) {
        return Map.of("answer", agent.ask(req.question()));
    }

    public record AgentRequest(String question) {}
}
```

Test:

```bash
curl -X POST http://localhost:8080/api/weather-agent/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in London and give me a 3-day forecast"}'
```

---

## 9. Tool Calling with RAG

Combine tools with RAG for maximum context — the model can both retrieve documents AND call APIs:

```java
@Bean
public ChatClient hybridClient(ChatClient.Builder builder, VectorStore vectorStore) {
    return builder
            .defaultSystem("You are a university assistant. " +
                    "Answer from internal docs when possible; use tools for live data.")
            .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
            .tools(weatherTools, timeTools, calendarTools)
            .build();
}
```

```java
String answer = hybridClient.prompt()
    .user("What is the vacation policy and what's the weather outside?")
    .call()
    .content();
// The model retrieves the vacation policy via RAG AND calls the weather tool
```

---

## 10. Hands-On Lab

### Lab 09.1: Calculator Agent

1. Create a `CalculatorTools` bean with `@Tool`-annotated methods: `add`, `subtract`, `multiply`, `divide`
2. Build a `POST /api/calc/ask` endpoint that accepts natural language math questions
3. The model should call the appropriate tool to compute the result
4. Test: "What is 125 * 48?", "Divide 1000 by 3"

### Lab 09.2: Database Query Agent

1. Create a `StudentTools` bean with `@Tool` methods that query a database:
   - `getStudentById(String id)` — returns student info
   - `getStudentsByCourse(String courseName)` — returns enrolled students
2. Use a simple in-memory list or H2 database (in Docker)
3. Build an endpoint `POST /api/student-agent/ask` that lets the user ask questions about students in natural language

### Lab 09.3: Weather Agent with Real API

1. Integrate with a free weather API (e.g., Open-Meteo, which requires no API key)
2. Use `RestClient` inside your `@Tool` method to call the weather API
3. Build a full conversational weather assistant that handles multi-turn questions
4. Add a "forecast" tool that returns 3-day forecasts

---

## 11. References

- Tool Calling: <https://docs.spring.io/spring-ai/reference/api/tools.html>
- Dynamic Tool Discovery: <https://docs.spring.io/spring-ai/reference/guides/dynamic-tool-search.html>
- OpenAI Function Calling: <https://platform.openai.com/docs/guides/function-calling>
- Open-Meteo API: <https://open-meteo.com/>

---

**Next:** [Module 10 — Advisors API →](10-advisors.md)