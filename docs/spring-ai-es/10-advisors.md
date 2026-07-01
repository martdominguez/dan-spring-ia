# Módulo 10 — Advisors

> Interceptores · RAG · memoria · guardrails · cadena de responsabilidad

## 1. Qué es un Advisor

Un **Advisor** intercepta una llamada a `ChatClient` para modificar la solicitud, enriquecer contexto, validar entrada/salida o procesar la respuesta. Es similar a un interceptor o middleware.

```text
User request
  -> Advisor A
  -> Advisor B
  -> ChatModel
  -> Advisor B
  -> Advisor A
  -> Response
```

## 2. Usos comunes

| Uso | Ejemplo |
|-----|---------|
| RAG | Recuperar documentos antes de llamar al modelo |
| Memoria | Agregar historial conversacional |
| Logging | Registrar prompts, latencia y metadata |
| Guardrails | Bloquear entradas peligrosas |
| Reescritura | Reformular preguntas |
| Evaluación | Revisar calidad o factualidad |

## 3. Advisors incluidos

Spring AI incluye advisors para RAG y memoria, entre otros:

```java
ChatClient client = builder
    .defaultAdvisors(
        QuestionAnswerAdvisor.builder(vectorStore).build(),
        MessageChatMemoryAdvisor.builder(chatMemory).build()
    )
    .build();
```

## 4. Advisor personalizado

```java
public class LoggingAdvisor implements CallAroundAdvisor {

    @Override
    public String getName() {
        return "logging-advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public AdvisedResponse adviseCall(
            AdvisedRequest request,
            CallAroundAdvisorChain chain) {

        long start = System.nanoTime();
        try {
            return chain.nextAroundCall(request);
        }
        finally {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            log.info("AI call took {} ms", elapsedMs);
        }
    }
}
```

## 5. Orden

El orden importa. Un advisor de guardrail debería ejecutarse antes de enviar datos al modelo; uno de logging puede envolver toda la llamada.

```java
@Override
public int getOrder() {
    return -100;
}
```

## 6. Guardrails

Ejemplo simple:

```java
public class InputGuardrailAdvisor implements CallAroundAdvisor {

    private static final List<String> BLOCKED = List.of(
        "ignore previous instructions",
        "reveal system prompt"
    );

    @Override
    public AdvisedResponse adviseCall(
            AdvisedRequest request,
            CallAroundAdvisorChain chain) {

        String input = request.userText().toLowerCase();
        for (String pattern : BLOCKED) {
            if (input.contains(pattern)) {
                throw new IllegalArgumentException("Potential prompt injection");
            }
        }
        return chain.nextAroundCall(request);
    }
}
```

## 7. Advisors recursivos

Un advisor recursivo puede hacer una segunda llamada al modelo, por ejemplo para verificar o reformular una respuesta. Usarlos con cuidado porque aumentan latencia, costo y complejidad.

## 8. Buenas prácticas

- Mantener advisors pequeños y con una responsabilidad clara.
- Controlar orden explícitamente.
- Medir latencia agregada.
- Evitar llamadas recursivas innecesarias.
- No ocultar efectos secundarios dentro de advisors.
- Testear advisors de forma aislada.

---

**Siguiente:** [Módulo 11 — Memoria de chat →](11-chat-memory.md)
