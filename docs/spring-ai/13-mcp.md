# Module 13 — Model Context Protocol (MCP)

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand what MCP is and why it matters
- Distinguish MCP Client vs. MCP Server roles
- Consume external MCP servers from Spring AI
- Expose Spring services as MCP servers
- Configure STDIO, SSE, and Streamable-HTTP transports
- Use MCP annotations

---

## 2. What Is the Model Context Protocol?

The **Model Context Protocol (MCP)** is an open standard that defines how AI applications communicate with external tools and data sources. Think of it as **"USB-C for AI"** — a universal interface that lets any AI client connect to any tool server.

### 2.1 The Problem MCP Solves

Before MCP, every AI framework (LangChain, Spring AI, custom apps) had its own way of defining and calling tools. If you built a "weather service" for LangChain, it wouldn't work with Spring AI without rewriting.

MCP standardizes this:
- **Tool servers** expose capabilities (functions, resources) via a protocol
- **AI clients** (like Spring AI) consume those tools transparently
- Tools can be shared across frameworks and languages

```
┌─────────────────────────┐         ┌─────────────────────────┐
│   Spring AI Application │         │    MCP Server (Java)    │
│   (MCP Client)          │◄───────►│  Tools: getWeather,     │
│                         │  MCP     │  searchDB, sendEmail    │
│   ChatClient → MCP API  │  Protocol│                         │
└─────────────────────────┘         └─────────────────────────┘
                                             │
                                     ┌───────┴───────┐
                                     ▼               ▼
                                ┌─────────┐   ┌──────────┐
                                │  Real    │   │ Database │
                                │ Weather  │   │          │
                                │ API      │   └──────────┘
                                └─────────┘
```

### 2.2 MCP Architecture

| Role | Description |
|------|-------------|
| **MCP Server** | Exposes tools and resources to AI clients (built with Spring AI or any MCP SDK) |
| **MCP Client** | Consumes tools from MCP servers; Spring AI acts as a client |
| **Transport** | Communication channel: STDIO, SSE, Streamable-HTTP |

---

## 3. MCP Client — Consuming External MCP Servers

### 3.1 Maven Dependency

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
```

### 3.2 Configuration

```yaml
spring:
  ai:
    mcp:
      client:
        enabled: true
        # Configure one or more MCP servers
        sse:
          connections:
            weather-server:
              url: http://localhost:8081
```

### 3.3 Using MCP Tools with ChatClient

When MCP client is enabled, all tools from connected MCP servers are automatically available:

```java
@Service
public class McpAgentService {

    private final ChatClient chatClient;

    public McpAgentService(ChatClient.Builder builder,
                            SyncMcpToolCallbackProvider toolProvider) {
        // Register all MCP tools as ChatClient tools
        this.chatClient = builder
                .defaultTools(toolProvider.getToolCallbacks())
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
```

The model now has access to all tools exposed by the MCP server — without you writing any tool code.

---

## 4. MCP Server — Exposing Spring Services as Tools

### 4.1 Maven Dependency

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
</dependency>
```

### 4.2 Defining Tools with Annotations

Spring AI MCP server annotations let you expose Java methods as MCP tools:

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

@Component
public class UniversityTools {

    @Tool(description = "Get student information by ID")
    public Student getStudent(
        @ToolParam(description = "Student ID") String studentId
    ) {
        return studentRepository.findById(studentId);
    }

    @Tool(description = "List all courses for a given semester")
    public List<Course> getCourses(
        @ToolParam(description = "Semester, e.g., '2026-Spring'") String semester
    ) {
        return courseRepository.findBySemester(semester);
    }

    record Student(String id, String name, String major) {}
    record Course(String code, String title, int credits) {}
}
```

### 4.3 Configuration

```yaml
spring:
  ai:
    mcp:
      server:
        enabled: true
        name: university-mcp-server
        version: 1.0.0
```

### 4.4 Running in Docker

```dockerfile
FROM eclipse-temurin:21
COPY target/university-mcp-server.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```yaml
services:
  mcp-server:
    build: .
    ports: ["8081:8081"]
```

---

## 5. MCP Transports

| Transport | Starter | Use Case |
|-----------|---------|----------|
| **STDIO** | `spring-ai-starter-mcp-server` | CLI tools, local development, model runners |
| **SSE (Server-Sent Events)** | `spring-ai-starter-mcp-server-webmvc` | HTTP-based, older MCP spec |
| **Streamable-HTTP** | `spring-ai-starter-mcp-server-webflux` | Modern, recommended for web deployments |

### STDIO Example (for local CLI tools)

```yaml
spring:
  ai:
    mcp:
      client:
        stdio:
          servers-configuration: classpath:mcp-servers.json
```

`mcp-servers.json`:

```json
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-filesystem", "/tmp"]
    },
    "github": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-github"]
    }
  }
}
```

---

## 6. MCP Annotations

Spring AI provides annotations for MCP server-side tool definitions:

### 6.1 Tool-Level Annotations

```java
@Tool(description = "Transfer money between accounts")
public TransferResult transfer(
    @ToolParam(description = "Source account IBAN") String fromAccount,
    @ToolParam(description = "Destination account IBAN") String toAccount,
    @ToolParam(description = "Amount in EUR") double amount
) {
    // Implementation
}
```

### 6.2 Special Parameters

You can inject special parameters via annotations:

| Annotation | Purpose |
|------------|---------|
| `@ToolParam` | Describe a method parameter for the model |
| `@ToolContext` | Inject runtime context (user, session) |

---

## 7. End-to-End Example: University MCP Server + Client

### 7.1 MCP Server Project

```xml
<!-- MCP Server POM -->
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
</dependencies>
```

```java
// Server tool definitions
@Component
public class UniversityTools {

    @Tool(description = "Get a student's GPA")
    public double getGpa(@ToolParam(description = "Student ID") String studentId) {
        return gpaRepository.findById(studentId).orElse(0.0);
    }

    @Tool(description = "Enroll a student in a course")
    public String enroll(
        @ToolParam(description = "Student ID") String studentId,
        @ToolParam(description = "Course code") String courseCode
    ) {
        enrollmentService.enroll(studentId, courseCode);
        return "Enrolled " + studentId + " in " + courseCode;
    }
}
```

### 7.2 MCP Client Project

```xml
<!-- MCP Client POM -->
<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-client</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
</dependencies>
```

```yaml
# Client application.yml
spring:
  ai:
    ollama:
      chat:
        model: llama3.2
    mcp:
      client:
        enabled: true
        sse:
          connections:
            university:
              url: http://localhost:8081
```

```java
// Client service — tools are automatically discovered from MCP server
@Service
public class UniversityAgentService {

    private final ChatClient chatClient;

    public UniversityAgentService(ChatClient.Builder builder,
                                  SyncMcpToolCallbackProvider mcpToolProvider) {
        this.chatClient = builder
                .defaultSystem("You are a university admin assistant.")
                .defaultTools(mcpToolProvider.getToolCallbacks())
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
```

### 7.3 Docker Compose for Both

```yaml
services:
  ollama:
    image: ollama/ollama:latest
    ports: ["11434:11434"]
    volumes: ["ollama_data:/root/.ollama"]

  mcp-server:
    build: ./mcp-server
    ports: ["8081:8081"]

  mcp-client:    # or just run the Spring Boot app locally
    build: ./mcp-client
    depends_on: [ollama, mcp-server]
    ports: ["8080:8080"]

volumes:
  ollama_data:
```

---

## 8. MCP Security Considerations

MCP is an evolving protocol — security is a work in progress. Best practices:

| Concern | Recommendation |
|---------|----------------|
| Authentication | Use standard HTTP auth (Spring Security, OAuth2) on Streamable-HTTP transport |
| Authorization | Restrict tools per user/role using `ToolContext` |
| Input validation | Validate tool parameters before executing |
| Rate limiting | Limit tool calls per conversation/session |
| Audit logging | Log all tool invocations for compliance |

---

## 9. Hands-On Lab

### Lab 13.1: Build an MCP Server

1. Create a Spring Boot project with `spring-ai-starter-mcp-server-webflux`
2. Define 3 tools:
   - `getTime()` — returns current time
   - `getWeather(String city)` — returns mock or real weather
   - `calculate(String expression)` — evaluates a math expression
3. Run the server in Docker on port 8081
4. Test with `curl` that tools are discoverable via the MCP protocol

### Lab 13.2: Build an MCP Client

1. Create a separate Spring Boot project with `spring-ai-starter-mcp-client` + Ollama starter
2. Connect to the MCP server from Lab 13.1
3. Build a `POST /api/agent` endpoint that uses the model + MCP tools
4. Test: "What time is it?", "What's the weather in Tokyo?", "Calculate 45 * 23"

---

## 10. References

- MCP Overview: <https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html>
- MCP Client Starters: <https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html>
- MCP Server Starters: <https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html>
- MCP Security: <https://docs.spring.io/spring-ai/reference/api/mcp/mcp-security.html>
- MCP Specification: <https://modelcontextprotocol.io/>
- Getting Started with MCP: <https://docs.spring.io/spring-ai/reference/guides/getting-started-mcp.html>

---

**Next:** [Module 14 — Observability →](14-observability.md)