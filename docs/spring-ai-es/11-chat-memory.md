# Módulo 11 — Memoria de chat y estado conversacional

> ChatMemory · historial · ventanas · JDBC · persistencia

## 1. Por qué hace falta memoria

Las llamadas a modelos son stateless por defecto. Si una conversación requiere continuidad, la aplicación debe almacenar y reenviar el contexto relevante.

Ejemplo:

```text
Usuario: My project uses Spring Boot 3.4.
Usuario: Which Spring AI starter should I add?
```

La segunda pregunta depende de la primera.

## 2. `ChatMemory`

Spring AI provee la abstracción `ChatMemory` para guardar mensajes por conversación.

```java
ChatMemory memory = MessageWindowChatMemory.builder()
    .maxMessages(20)
    .build();
```

## 3. Advisor de memoria

```java
ChatClient client = builder
    .defaultAdvisors(
        MessageChatMemoryAdvisor.builder(memory).build()
    )
    .build();
```

Cada llamada puede incluir un identificador de conversación:

```java
String answer = chatClient.prompt()
    .user("Continue with the previous example")
    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
    .call()
    .content();
```

## 4. Estrategias de ventana

| Estrategia | Descripción |
|------------|-------------|
| Últimos N mensajes | Simple y predecible |
| Ventana por tokens | Evita exceder contexto |
| Resumen progresivo | Comprime historial antiguo |
| Memoria persistente | Mantiene estado entre reinicios |

## 5. Persistencia JDBC

Para persistir conversaciones:

```java
@Bean
ChatMemory chatMemory(JdbcChatMemoryRepository repository) {
    return MessageWindowChatMemory.builder()
        .chatMemoryRepository(repository)
        .maxMessages(20)
        .build();
}
```

Configuración típica:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
```

## 6. Privacidad y retención

La memoria puede contener información sensible. Definir:

- Tiempo de retención.
- Borrado por usuario o sesión.
- Cifrado si corresponde.
- Exclusión de secretos.
- Auditoría de acceso.

## 7. Endpoint de ejemplo

```java
@PostMapping("/chat/{sessionId}")
public String chat(@PathVariable String sessionId, @RequestBody String message) {
    return chatClient.prompt()
        .user(message)
        .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
        .call()
        .content();
}
```

## 8. Buenas prácticas

- No enviar todo el historial si no hace falta.
- Separar memoria por usuario, tenant o sesión.
- Resumir conversaciones largas.
- Permitir borrar memoria.
- Evitar guardar datos sensibles innecesarios.

---

**Siguiente:** [Módulo 12 — Multimodalidad →](12-multimodality.md)
