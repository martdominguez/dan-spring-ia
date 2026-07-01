# Módulo 03 — Primeros pasos: primera aplicación Spring AI

> Bootstrap · dependencias · configuración · primer chat · Docker Compose

## 1. Crear el proyecto

Se puede iniciar desde Spring Initializr con:

- Java 21.
- Maven.
- Spring Boot 3.4.x.
- Dependencias: Spring Web y Spring AI Ollama.

URL de ejemplo:

```text
https://start.spring.io/#!type=maven-project&language=java&platformVersion=3.4.0&packaging=jar&jvmVersion=21&groupId=edu.university&artifactId=spring-ai-demo&name=spring-ai-demo&description=Spring%20AI%20demo&packageName=edu.university.springai&dependencies=web,spring-ai-ollama
```

## 2. Dependencias Maven

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
</dependencies>
```

## 3. Infraestructura local

`docker-compose.yml` base:

```yaml
services:
  ollama:
    image: ollama/ollama
    container_name: ollama
    ports:
      - "11434:11434"
    volumes:
      - ollama:/root/.ollama

volumes:
  ollama:
```

Levantar Ollama y descargar modelos:

```bash
docker compose up -d ollama
docker exec -it ollama ollama pull llama3.2
docker exec -it ollama ollama pull nomic-embed-text
```

## 4. Configuración de Spring AI

```yaml
spring:
  application:
    name: spring-ai-demo
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.2
          temperature: 0.2
      embedding:
        options:
          model: nomic-embed-text
```

Spring Boot auto-configura los beans necesarios cuando el starter está en el classpath.

## 5. `ChatClient.Builder`

Una práctica habitual es exponer un `ChatClient` configurado:

```java
@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
            .defaultSystem("You are a concise Java and Spring assistant.")
            .build();
    }
}
```

## 6. Controlador "Hello World"

```java
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
            .user(message)
            .call()
            .content();
    }
}
```

Probar:

```bash
curl "http://localhost:8080/chat?message=Explain%20Spring%20AI"
```

## 7. Streaming

```java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> stream(@RequestParam String message) {
    return chatClient.prompt()
        .user(message)
        .stream()
        .content();
}
```

El streaming mejora la percepción de latencia en respuestas largas.

## 8. Problemas comunes

| Síntoma | Causa probable | Revisión |
|---------|----------------|----------|
| Connection refused | Ollama no está corriendo | `docker ps`, `docker logs ollama` |
| Modelo no encontrado | Falta `ollama pull` | Descargar el modelo |
| Respuestas lentas | Hardware limitado o modelo grande | Usar `llama3.2` u otro modelo liviano |
| Bean faltante | Starter incorrecto | Revisar dependencias Maven |

## 9. Ideas clave

- El starter de Ollama permite trabajar localmente sin API key.
- `ChatClient` es la entrada recomendada para aplicaciones.
- La configuración vive en `spring.ai.*`.
- Docker Compose facilita reproducir la infraestructura.

---

**Siguiente:** [Módulo 04 — Modelos de chat y ChatClient →](04-chat-models-chatclient.md)
