# Módulo 04 — Modelos de chat y API ChatClient

> ChatModel · ChatClient · streaming · opciones · proveedores

## 1. `ChatModel` y `ChatClient`

`ChatModel` es la interfaz de bajo nivel para enviar prompts a un modelo de chat. `ChatClient` es la API fluida recomendada para código de aplicación.

```java
String content = chatClient.prompt()
    .user("Explain dependency injection in Spring")
    .call()
    .content();
```

`ChatClient` se parece a `RestClient`: permite definir defaults, opciones por llamada, advisors, herramientas y formatos de salida.

## 2. Mensajes y roles

```java
String answer = chatClient.prompt()
    .system("You are a helpful assistant for Java developers.")
    .user("What is a Spring Boot starter?")
    .call()
    .content();
```

El mensaje de sistema fija comportamiento. El mensaje de usuario contiene la consulta concreta.

## 3. Defaults reutilizables

```java
@Bean
ChatClient chatClient(ChatClient.Builder builder) {
    return builder
        .defaultSystem("""
            You are a technical assistant.
            Prefer concise answers and include Java examples when useful.
            """)
        .build();
}
```

Los defaults ayudan a mantener consistencia sin repetir instrucciones en cada llamada.

## 4. Opciones por llamada

```java
String creative = chatClient.prompt()
    .user("Suggest names for a developer tool")
    .options(ChatOptions.builder()
        .temperature(0.8)
        .build())
    .call()
    .content();
```

Usar temperaturas bajas para respuestas determinísticas y más altas para ideación.

## 5. Respuestas sincrónicas

```java
ChatResponse response = chatClient.prompt()
    .user("Summarize RAG")
    .call()
    .chatResponse();

String text = response.getResult().getOutput().getText();
```

La respuesta completa incluye metadata del modelo, uso de tokens y resultados.

## 6. Streaming

```java
Flux<String> stream = chatClient.prompt()
    .user("Write a detailed explanation of vector databases")
    .stream()
    .content();
```

En APIs web:

```java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> stream(@RequestParam String q) {
    return chatClient.prompt().user(q).stream().content();
}
```

## 7. Salida tipada

```java
record Answer(String summary, List<String> keyPoints) {}

Answer answer = chatClient.prompt()
    .user("Summarize the benefits of Spring AI")
    .call()
    .entity(Answer.class);
```

Esto es preferible a parsear JSON manualmente.

## 8. Comparación de proveedores

| Proveedor | Fortalezas | Consideraciones |
|-----------|------------|-----------------|
| Ollama | Local, sin API key, útil para desarrollo | Depende del hardware local |
| OpenAI | Calidad, multimodalidad, tooling amplio | Requiere API key y costo por uso |
| Anthropic | Buen razonamiento y contexto largo | API externa |
| Azure OpenAI | Integración enterprise | Configuración Azure |
| Bedrock | Catálogo AWS | Configuración IAM y región |

Spring AI busca que el cambio de proveedor impacte principalmente en configuración.

## 9. Ejemplo de configuración Ollama

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.2
          temperature: 0.2
```

## 10. Buenas prácticas

- Centralizar `ChatClient` con defaults claros.
- Usar prompts de sistema pequeños y específicos.
- Ajustar temperatura según el tipo de tarea.
- Usar streaming para respuestas largas.
- Preferir `entity(...)` cuando la aplicación necesita datos estructurados.
- Medir latencia y tokens desde el comienzo.

---

**Siguiente:** [Módulo 05 — Prompts e ingeniería de prompts →](05-prompts-prompt-engineering.md)
