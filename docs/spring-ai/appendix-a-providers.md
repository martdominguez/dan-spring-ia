# Appendix A — Provider Reference Guide

> Quick-start configuration for each AI model provider in Spring AI 2.0.0

---

## Chat Model Providers

### Ollama (Local, Docker — Default for this course)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: llama3.2
        options:
          temperature: 0.7
          top-p: 0.9
          num-predict: 500
      embedding:
        model: nomic-embed-text
```

```bash
docker exec -it ollama ollama pull llama3.2
docker exec -it ollama ollama pull nomic-embed-text
```

| Feature | Supported |
|---------|-----------|
| Chat | ✅ |
| Streaming | ✅ |
| Embedding | ✅ |
| Vision | ✅ (llama3.2-vision, llava) |
| Tool calling | ✅ |
| Structured output | ✅ |
| API key required | ❌ |

---

### OpenAI

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        model: gpt-4o
        options:
          temperature: 0.7
          max-tokens: 1000
      embedding:
        model: text-embedding-3-small
      image:
        model: dall-e-3
      audio:
        transcription:
          model: whisper-1
        speech:
          model: tts-1
```

| Feature | Supported |
|---------|-----------|
| Chat | ✅ |
| Streaming | ✅ |
| Embedding | ✅ |
| Vision | ✅ (GPT-4o) |
| Tool calling | ✅ |
| Structured output | ✅ (JSON mode) |
| Image generation | ✅ (DALL·E 3) |
| Audio transcription | ✅ (Whisper) |
| Text-to-speech | ✅ (TTS) |
| Moderation | ✅ |

---

### Anthropic (Claude)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-anthropic</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY}
      chat:
        model: claude-3-5-sonnet-20241022
        options:
          temperature: 0.7
          max-tokens: 4096
```

| Feature | Supported |
|---------|-----------|
| Chat | ✅ |
| Streaming | ✅ |
| Vision | ✅ |
| Tool calling | ✅ |
| Structured output | ✅ |
| Context window | 200K tokens |

---

### Google GenAI (Gemini)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-vertex-ai-gemini</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    vertex:
      ai:
        gemini:
          project-id: ${GCP_PROJECT_ID}
          location: us-central1
          chat:
            model: gemini-2.0-flash
          embedding:
            model: text-embedding-004
```

| Feature | Supported |
|---------|-----------|
| Chat | ✅ |
| Streaming | ✅ |
| Vision | ✅ |
| Tool calling | ✅ |
| Embedding | ✅ |
| Context window | 2M tokens (Gemini 1.5 Pro) |

---

### Azure OpenAI

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-azure-openai</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    azure:
      openai:
        api-key: ${AZURE_OPENAI_KEY}
        endpoint: ${AZURE_OPENAI_ENDPOINT}
        chat:
          deployment-name: gpt-4o
        embedding:
          deployment-name: text-embedding-3-small
```

---

### Mistral AI

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-mistral-ai</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    mistralai:
      api-key: ${MISTRAL_API_KEY}
      chat:
        model: mistral-large-latest
      embedding:
        model: mistral-embed
```

---

### DeepSeek

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-deepseek</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    deepseek:
      api-key: ${DEEPSEEK_API_KEY}
      chat:
        model: deepseek-chat
      reasoning:
        model: deepseek-reasoner
```

---

### Amazon Bedrock

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-bedrock</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    bedrock:
      aws:
        region: us-east-1
      converse:
        chat:
          model: anthropic.claude-3-5-sonnet-20241022-v2:0
```

---

## Embedding-Only Providers

### ONNX Transformers (Local, no API)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-onnx-embedding-spring-boot-starter</artifactId>
</dependency>
```

Runs embedding models locally via ONNX Runtime — no API calls needed.

### PostgresML

```yaml
spring:
  ai:
    postgresml:
      embedding:
        model: all-MiniLM-L12-v2
```

---

## Feature Matrix Summary

| Provider | Chat | Embedding | Vision | Tools | Image Gen | Audio | Moderation |
|----------|------|-----------|--------|-------|-----------|-------|-----------|
| Ollama | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| OpenAI | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Anthropic | ✅ | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ |
| Google | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| Azure | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| Mistral | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ | ✅ |
| DeepSeek | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ | ❌ |
| Bedrock | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |

---

[← Back to INDEX](INDEX.md) · [Appendix B →](appendix-b-vector-stores.md)