# Módulo 16 — Construcción de agentes de IA efectivos

> Agentes · planificación · tools · RAG · memoria · producción

## 1. Qué es un agente

Un **agente de IA** combina un modelo con herramientas, memoria, contexto recuperado y lógica de control para resolver tareas que pueden requerir varios pasos.

Un chatbot simple responde una pregunta. Un agente puede:

- Decidir que necesita buscar contexto.
- Llamar herramientas.
- Interpretar resultados.
- Mantener estado.
- Producir una respuesta final con fuentes o acciones realizadas.

## 2. Patrones de agente

| Patrón | Descripción | Uso |
|--------|-------------|-----|
| Single-step | Una llamada al modelo | Q&A simple |
| Tool-augmented | Modelo con herramientas | Consultas a APIs |
| ReAct | Razonamiento + acción iterativa | Tareas multi-paso |
| Planner/executor | Planifica y ejecuta pasos | Flujos complejos |
| Multi-agent | Especialistas coordinados | Dominios amplios |
| Routing | Dirige a handler especializado | Clasificación de consultas |

## 3. ReAct

ReAct alterna razonamiento y acciones. En una implementación con Spring AI, las acciones son tools y el razonamiento queda dentro del modelo.

```text
Usuario pregunta
  -> modelo decide herramienta
  -> tool devuelve datos
  -> modelo decide si necesita otra tool
  -> respuesta final
```

## 4. Arquitectura de referencia

```text
Spring Boot app
├── ChatClient
│   ├── System prompt
│   ├── Advisors
│   │   ├── RAG
│   │   ├── Memory
│   │   └── Guardrails
│   └── Tools
│       ├── Documentation search
│       ├── Calculator
│       └── External APIs
├── VectorStore
├── ChatMemory
└── Observability
```

## 5. Configuración de un agente

```java
@Bean
ChatClient referenceAgent(
        ChatClient.Builder builder,
        VectorStore vectorStore,
        ChatMemory chatMemory,
        DocumentationTools tools) {

    return builder
        .defaultSystem("""
            You are a Spring AI reference assistant.
            Answer using retrieved context when available.
            Use tools when external or computed data is required.
            If information is missing, say so.
            """)
        .defaultTools(tools)
        .defaultAdvisors(
            MessageChatMemoryAdvisor.builder(chatMemory).build(),
            QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().topK(5).build())
                .build(),
            new InputGuardrailAdvisor()
        )
        .build();
}
```

## 6. Tools de ejemplo

```java
@Component
public class DocumentationTools {

    @Tool(description = "Search Spring AI reference documentation")
    public List<String> searchReference(
        @ToolParam(description = "Search keyword") String keyword) {
        return documentationService.search(keyword);
    }

    @Tool(description = "Calculate a numeric expression")
    public String calculate(
        @ToolParam(description = "Expression") String expression) {
        return calculator.evaluate(expression);
    }
}
```

## 7. Controladores

```java
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final ChatClient agent;

    @PostMapping("/ask")
    public AgentResponse ask(@RequestBody AgentRequest request) {
        String answer = agent.prompt()
            .user(request.message())
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, request.sessionId()))
            .call()
            .content();

        return new AgentResponse(answer);
    }
}
```

## 8. Consideraciones de producción

| Área | Recomendación |
|------|---------------|
| Seguridad | Validar tools, permisos y datos de entrada |
| Costos | Medir tokens y limitar loops |
| Latencia | Timeouts, streaming y cache cuando aplique |
| Observabilidad | Trazas por tool, RAG y modelo |
| Calidad | Evaluación semántica y tests de regresión |
| Memoria | Retención, privacidad y borrado |
| Resiliencia | Retries controlados y circuit breakers |

## 9. Guardrails

```java
public class InputGuardrailAdvisor implements CallAroundAdvisor {
    private static final List<String> BLOCKED_PATTERNS = List.of(
        "ignore previous instructions",
        "reveal system prompt"
    );

    @Override
    public AdvisedResponse adviseCall(
            AdvisedRequest request,
            CallAroundAdvisorChain chain) {
        String userInput = request.userText().toLowerCase();
        for (String pattern : BLOCKED_PATTERNS) {
            if (userInput.contains(pattern)) {
                throw new IllegalArgumentException("Potential prompt injection");
            }
        }
        return chain.nextAroundCall(request);
    }
}
```

## 10. Catálogo de patrones

### 10.1 Routing

```java
record RouteDecision(String category, String reasoning) {}

RouteDecision decision = routerClient.prompt()
    .user("""
        Classify this question into:
        - REFERENCE
        - TECHNICAL
        - GENERAL

        Question: %s
        """.formatted(question))
    .call()
    .entity(RouteDecision.class);
```

### 10.2 Fan-out / fan-in

```java
List<String> partialAnswers = subQuestions.parallelStream()
    .map(q -> chatClient.prompt().user(q).call().content())
    .toList();

String finalAnswer = chatClient.prompt()
    .user("Synthesize these answers:\n" + String.join("\n", partialAnswers))
    .call()
    .content();
```

## 11. Ideas clave

- Un agente es una composición de modelo, contexto, memoria, herramientas y control.
- Tool calling debe diseñarse con seguridad.
- RAG aporta conocimiento; memoria aporta continuidad.
- Observabilidad y evaluación son obligatorias para producción.

---

Ver también:

- [Apéndice A — Guía de proveedores](appendix-a-providers.md)
- [Apéndice B — Guía de vector stores](appendix-b-vector-stores.md)
