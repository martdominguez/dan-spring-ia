# Module 05 — Prompts and Prompt Engineering

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand the `Prompt` and `Message` abstractions
- Build prompt templates with variable substitution
- Apply prompt engineering patterns (few-shot, chain-of-thought, ReAct)
- Manage system, user, and assistant roles
- Implement a configurable prompt template service

---

## 2. The Prompt Abstraction

A `Prompt` in Spring AI wraps a list of `Message` objects. Each message has a `MessageType` (role) and content:

```java
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.prompt.Prompt;

Message system = new SystemMessage("You are a helpful tutor.");
Message user = new UserMessage("Explain dependency injection.");

Prompt prompt = new Prompt(List.of(system, user));
```

### Message Types

| Class | Role | Purpose |
|-------|------|---------|
| `SystemMessage` | System | Sets behavior, context, persona |
| `UserMessage` | User | The user's input or question |
| `AssistantMessage` | Assistant | Model's previous response (for multi-turn) |
| `ToolResponseMessage` | Tool | Result returned by a tool (Module 09) |

### Passing a Prompt to ChatClient

```java
// Direct prompt
ChatResponse response = chatClient.prompt(prompt)
    .call()
    .chatResponse();

// Or use the fluent builder
String content = chatClient.prompt()
    .system("You are a tutor.")
    .user("Explain DI.")
    .call()
    .content();
```

---

## 3. Prompt Templates

### 3.1 The Problem

Without templates, you'd build prompts via string concatenation:

```java
// DON'T DO THIS
String prompt = "Translate the following " + language + " text to English: " + text;
```

This is error-prone, hard to maintain, and mixes logic with content.

### 3.2 The Solution: PromptTemplate

Spring AI uses `StringTemplate` for variable substitution. A `PromptTemplate` is like a **View** in Spring MVC:

```java
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.messages.UserMessage;

String template = "Translate the following {language} text to English: {text}";

PromptTemplate promptTemplate = new PromptTemplate(template);

Message userMessage = promptTemplate.createMessage(Map.of(
    "language", "Spanish",
    "text", "El gato duerme en el sofá."
));

String response = chatClient.prompt()
    .messages(userMessage)
    .call()
    .content();
```

### 3.3 Loading Templates from Files

For maintainability, store templates as resource files:

```
src/main/resources/prompts/
├── system/
│   └── tutor.st
├── translate.st
└── summarize.st
```

```
# src/main/resources/prompts/translate.st
Translate the following {language} text to {targetLanguage}.
Provide only the translated text, no explanations.

Text to translate:
{text}
```

Load and render:

```java
import org.springframework.core.io.Resource;
import org.springframework.core.io.ClassPathResource;

Resource templateResource = new ClassPathResource("prompts/translate.st");
PromptTemplate template = new PromptTemplate(templateResource);

Prompt prompt = template.createPrompt(Map.of(
    "language", "Spanish",
    "targetLanguage", "English",
    "text", "El gato duerme en el sofá."
));

String response = chatClient.prompt(prompt).call().content();
```

### 3.4 System Templates

Combine a system template with a user message:

```java
// src/main/resources/prompts/system/tutor.st
You are a {subject} tutor at a university level.
Provide clear, accurate, and well-structured explanations.
Use examples when helpful. Keep answers under {maxWords} words.
```

```java
PromptTemplate systemTemplate = new PromptTemplate(
    new ClassPathResource("prompts/system/tutor.st"));

String systemText = systemTemplate.render(Map.of(
    "subject", "software engineering",
    "maxWords", "300"
));

String answer = chatClient.prompt()
    .system(systemText)
    .user("What is the CAP theorem?")
    .call()
    .content();
```

---

## 4. Prompt Engineering Patterns

### 4.1 Zero-shot

Ask the model directly with no examples:

```java
String result = chatClient.prompt()
    .user("Classify the sentiment of this review as POSITIVE, NEGATIVE, or NEUTRAL: " +
          "'The product arrived broken and customer service was rude.'")
    .call()
    .content();
// "NEGATIVE"
```

### 4.2 Few-shot

Provide examples before the actual query:

```java
String fewShotPrompt = """
    Classify the sentiment of each review.

    Review: "Amazing product, fast delivery!"
    Sentiment: POSITIVE

    Review: "Terrible quality, would not buy again."
    Sentiment: NEGATIVE

    Review: "The product is okay, nothing special."
    Sentiment: NEUTRAL

    Review: "{review}"
    Sentiment:
    """;

PromptTemplate template = new PromptTemplate(fewShotPrompt);
String result = chatClient.prompt()
    .user(template.render(Map.of("review", "Best purchase I've made all year!")))
    .call()
    .content();
// "POSITIVE"
```

### 4.3 Chain-of-Thought (CoT)

Encourage step-by-step reasoning:

```java
String cotPrompt = """
    You are a math tutor. Solve the following problem step by step.
    Show your reasoning at each step, then provide the final answer.

    Problem: {problem}
    """;

// CoT trigger phrase — research shows this improves reasoning
String enhanced = cotPrompt + "\n\nTake a deep breath and work on this step by step.";
```

### 4.4 ReAct (Reasoning + Acting)

The ReAct pattern alternates reasoning and tool execution:

```
Thought: I need to look up the current temperature in Madrid.
Action: getWeather("Madrid")
Observation: 25°C, sunny
Thought: Now I can answer the user's question.
Answer: The temperature in Madrid is currently 25°C and sunny.
```

> Spring AI supports ReAct through tool calling (Module 09) and the Advisors API (Module 10).

### 4.5 Role-based Prompting

Assign a specific expert role:

```java
@Bean
public ChatClient chatClient(ChatClient.Builder builder) {
    return builder
            .defaultSystem("""
                You are a senior software architect with 20 years of experience.
                You specialize in distributed systems, microservices, and event-driven architecture.
                Provide technically precise answers with code examples.
                """)
            .build();
}
```

### 4.6 Structured Format Requests

Ask for specific output formats:

```java
String prompt = """
    Analyze the following code snippet and provide:
    1. A summary (2 sentences)
    2. Potential bugs (bullet list)
    3. Suggested improvements (numbered list)

    Code:
    ```java
    {code}
    ```
    """;
```

---

## 5. Building a Configurable Prompt Template Service

### 5.1 Service Design

```java
package edu.university.springai.prompts;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PromptService {

    private final ResourceLoader resourceLoader;

    public PromptService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public PromptTemplate loadTemplate(String path) {
        Resource resource = resourceLoader.getResource("classpath:prompts/" + path);
        return new PromptTemplate(resource);
    }

    public String render(String templatePath, Map<String, Object> variables) {
        return loadTemplate(templatePath).render(variables);
    }
}
```

### 5.2 Prompt Repository

Store all templates under `src/main/resources/prompts/`:

```
prompts/
├── system/
│   ├── tutor.st
│   ├── code-reviewer.st
│   └── data-analyst.st
├── tasks/
│   ├── translate.st
│   ├── summarize.st
│   ├── classify-sentiment.st
│   └── extract-entities.st
```

### 5.3 Usage Example

```java
@RestController
@RequestMapping("/api/translate")
public class TranslateController {

    private final ChatClient chatClient;
    private final PromptService promptService;

    public TranslateController(ChatClient chatClient, PromptService promptService) {
        this.chatClient = chatClient;
        this.promptService = promptService;
    }

    @PostMapping
    public String translate(@RequestBody TranslateRequest request) {
        String userPrompt = promptService.render("tasks/translate.st", Map.of(
            "language", request.sourceLanguage(),
            "targetLanguage", request.targetLanguage(),
            "text", request.text()
        ));

        return chatClient.prompt()
                .user(userPrompt)
                .call()
                .content();
    }

    public record TranslateRequest(String sourceLanguage, String targetLanguage, String text) {}
}
```

---

## 6. Multi-Turn Conversations (Preview)

For multi-turn conversations, include `AssistantMessage` objects in the message list:

```java
List<Message> conversation = new ArrayList<>();
conversation.add(new SystemMessage("You are a patient coding tutor."));
conversation.add(new UserMessage("What is a stream in Java?"));
conversation.add(new AssistantMessage("A stream in Java is a sequence of elements..."));
conversation.add(new UserMessage("How is it different from a collection?"));

Prompt prompt = new Prompt(conversation);
String response = chatClient.prompt(prompt).call().content();
```

> We cover conversation memory comprehensively in [Module 11](11-chat-memory.md).

---

## 7. Best Practices

| Practice | Do | Don't |
|----------|----|----|
| **Clarity** | Be specific about the desired output | Use vague instructions |
| **Context** | Provide sufficient background | Assume the model knows your domain |
| **Examples** | Use few-shot for complex tasks | Rely on zero-shot for nuanced classification |
| **Format** | Specify exact output format | Let the model decide the format |
| **Constraints** | Set explicit limits (word count, style) | Leave constraints implicit |
| **Templates** | Use `PromptTemplate` + resource files | Hardcode prompts in Java strings |
| **Variables** | Parameterize all dynamic content | Build prompts via concatenation |
| **Testing** | Test prompts with different inputs | Assume one test case covers all cases |

---

## 8. Hands-On Lab

### Lab 05.1: Sentiment Analysis Service

**Objective:** Build a sentiment analysis API using few-shot prompting.

1. Create a prompt template `prompts/tasks/classify-sentiment.st` with 3 few-shot examples
2. Build a `SentimentController` with endpoint `POST /api/sentiment` that accepts a text review
3. The service should return `POSITIVE`, `NEGATIVE`, or `NEUTRAL`
4. Test with at least 10 different reviews and measure accuracy

### Lab 05.2: Configurable Code Reviewer

**Objective:** Build a configurable code review assistant.

1. Create a system prompt template `prompts/system/code-reviewer.st` that accepts variables: `{language}`, `{focus}` (e.g., "security", "performance", "readability")
2. Create a user prompt template that accepts `{code}` and `{context}`
3. Build a `CodeReviewController` with endpoint `POST /api/review`
4. Request body: `{ "code": "...", "language": "Java", "focus": "security" }`
5. Return a structured review: summary, issues (list), and suggestions (list)

### Lab 05.3: Prompt Template Library

1. Create a reusable `PromptService` that loads templates from the classpath
2. Build a small library of at least 5 prompt templates for different tasks:
   - Summarization
   - Translation
   - Entity extraction
   - Question answering
   - Code explanation
3. Create a demo controller that showcases each template

---

## 9. References

- Spring AI Prompt API: <https://docs.spring.io/spring-ai/reference/api/prompt.html>
- Prompt Engineering Patterns: <https://docs.spring.io/spring-ai/reference/api/chat/prompt-engineering-patterns.html>
- Prompt Engineering Guide: <https://www.promptingguide.ai>
- Chain-of-Thought Paper (Wei et al., 2022): <https://arxiv.org/abs/2201.11903>
- ReAct Paper (Yao et al., 2022): <https://arxiv.org/abs/2210.03629>
- StringTemplate: <https://www.stringtemplate.org/>

---

**Next:** [Module 06 — Structured Output →](06-structured-output.md)