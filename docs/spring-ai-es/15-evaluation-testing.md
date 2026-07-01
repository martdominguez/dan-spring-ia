# Módulo 15 — Evaluación y testing de modelos

> Relevancia · factualidad · LLM-as-a-Judge · Testcontainers · regresiones

## 1. Por qué evaluar

Las aplicaciones con IA generativa no se validan solo con tests determinísticos. También hay que medir si las respuestas son relevantes, fieles al contexto, seguras y estables ante cambios de modelo o prompt.

## 2. Tipos de evaluación

| Tipo | Objetivo |
|------|----------|
| Relevancia | La respuesta contesta la pregunta |
| Factualidad | La respuesta coincide con el contexto |
| Groundedness | No inventa fuera de las fuentes |
| Formato | Cumple el contrato esperado |
| Regresión | Cambios no degradan casos conocidos |
| Seguridad | Respeta guardrails y políticas |

## 3. API `Evaluator`

Spring AI provee evaluadores para revisar respuestas generadas.

```java
EvaluationRequest request = new EvaluationRequest(
    "What is Spring AI?",
    List.of(new Document("Spring AI is a framework for AI engineering in Java.")),
    "Spring AI is a Java framework for building AI applications."
);

EvaluationResponse response = evaluator.evaluate(request);
boolean ok = response.isPass();
```

## 4. Evaluación de relevancia

```java
RelevancyEvaluator evaluator = new RelevancyEvaluator(chatClientBuilder);

EvaluationResponse response = evaluator.evaluate(request);
```

Sirve para detectar respuestas evasivas, incompletas o fuera de tema.

## 5. Fact-checking

Un evaluador de factualidad compara respuesta contra contexto. Es especialmente útil en RAG:

```java
FactCheckingEvaluator evaluator = new FactCheckingEvaluator(chatClientBuilder);
boolean factual = evaluator.evaluate(request).isPass();
```

## 6. Evaluadores personalizados

```java
public class MaxLengthEvaluator implements Evaluator {

    private final int maxLength;

    public MaxLengthEvaluator(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public EvaluationResponse evaluate(EvaluationRequest request) {
        boolean passed = request.response().length() <= maxLength;
        return new EvaluationResponse(
            passed,
            passed ? 1.0 : 0.0,
            passed ? "Within limit" : "Too long"
        );
    }
}
```

## 7. LLM-as-a-Judge

Un modelo puede actuar como juez de otra respuesta. Es flexible, pero requiere cuidado:

- Usar prompts de evaluación claros.
- Separar modelo juez del modelo evaluado cuando sea posible.
- Revisar muestras manualmente.
- No tratar el score como verdad absoluta.
- Versionar casos de prueba.

## 8. Tests de integración con Testcontainers

```java
@SpringBootTest
@Testcontainers
class RagIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("pgvector/pgvector:pg17");

    @Test
    void answersFromIndexedDocumentation() {
        // ingest documents
        // ask question
        // evaluate relevance and factuality
    }
}
```

## 9. Dataset de evaluación

Definir casos pequeños y representativos:

```java
record EvalCase(
    String id,
    String question,
    List<Document> context,
    String expectedBehavior
) {}
```

Los casos deberían cubrir:

- Preguntas respondibles.
- Preguntas sin contexto suficiente.
- Ambigüedad.
- Prompt injection.
- Formatos estructurados.

## 10. Buenas prácticas

- Separar tests rápidos de evaluaciones costosas.
- Ejecutar regresiones antes de cambiar prompts o modelos.
- Guardar outputs y scores para comparar tendencias.
- Evaluar RAG completo, no solo el LLM.
- Combinar tests determinísticos con evaluación semántica.

---

**Siguiente:** [Módulo 16 — Agentes de IA →](16-agents.md)
