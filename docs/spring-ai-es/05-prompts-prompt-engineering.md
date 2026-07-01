# Módulo 05 — Prompts e ingeniería de prompts

> Templates · roles · few-shot · chain-of-thought · ReAct

## 1. Qué es un prompt

Un **prompt** es la especificación de la tarea enviada al modelo. En aplicaciones reales combina instrucciones, contexto, datos de entrada, restricciones de formato y ejemplos.

Un buen prompt define:

- Rol del modelo.
- Tarea concreta.
- Contexto disponible.
- Restricciones y formato de salida.
- Criterios de calidad observables.

## 2. Roles

| Rol | Uso |
|-----|-----|
| System | Comportamiento global y límites |
| User | Solicitud actual |
| Assistant | Respuestas previas |
| Tool | Resultados de herramientas |

```java
String answer = chatClient.prompt()
    .system("You are a precise Spring Boot assistant.")
    .user("Explain @Configuration in one paragraph.")
    .call()
    .content();
```

## 3. Templates

Los templates permiten reutilizar prompts con variables:

```java
PromptTemplate template = new PromptTemplate("""
    Explain the following concept for a {level} audience:

    Concept: {concept}
    Maximum length: {maxWords} words
    """);

Prompt prompt = template.create(Map.of(
    "level", "intermediate Java developer",
    "concept", "vector embeddings",
    "maxWords", 120
));
```

## 4. Patrones de prompt engineering

### 4.1 Instrucción directa

```text
Summarize this text in five bullet points.
```

Útil para tareas simples y determinísticas.

### 4.2 Few-shot

Se dan ejemplos antes de la consulta real:

```text
Classify sentiment.

Text: "The API is fast and clear"
Label: positive

Text: "The setup failed three times"
Label: negative

Text: "{input}"
Label:
```

Mejora consistencia cuando la etiqueta o formato no es obvio.

### 4.3 Chain-of-thought controlado

Para producción, suele convenir pedir razonamiento interno y respuesta final concisa sin exponer todo el razonamiento:

```text
Analyze the problem carefully. Return only the final answer and a short justification.
```

### 4.4 ReAct

ReAct combina razonamiento y acciones:

```text
When needed, use tools to gather facts before answering.
Do not invent external data.
```

En Spring AI se implementa mediante tool calling y advisors.

## 5. Delimitadores y contexto

Separar instrucciones de datos evita ambigüedad:

```text
Use only the context between <context> tags.

<context>
{retrievedDocuments}
</context>

Question: {question}
```

## 6. Prompts en archivos

Guardar prompts en `src/main/resources/prompts` facilita versionado y revisión.

```text
src/main/resources/prompts/
├── rag-system.st
├── classify-sentiment.st
└── summarize-document.st
```

## 7. Errores comunes

| Error | Consecuencia | Mejora |
|------|--------------|--------|
| Instrucciones vagas | Respuestas inconsistentes | Definir tarea y formato |
| Demasiado contexto | Mayor latencia y ruido | Recuperar solo lo relevante |
| Formato implícito | Parsing frágil | Usar salida estructurada |
| Mezclar datos e instrucciones | Riesgo de prompt injection | Delimitar contexto |
| No evaluar cambios | Regresiones silenciosas | Crear casos de prueba |

## 8. Ejemplo con Spring AI

```java
record Summary(String title, List<String> bullets) {}

Summary summary = chatClient.prompt()
    .system("Summarize technical text for Java developers.")
    .user("""
        Text:
        {text}

        Return a concise structured summary.
        """)
    .call()
    .entity(Summary.class);
```

## 9. Práctica opcional

Crear un template para clasificar sentimiento con tres ejemplos few-shot y devolver:

```java
record SentimentResult(String label, double confidence, String explanation) {}
```

## 10. Ideas clave

- Prompt engineering es diseño de interfaz entre aplicación y modelo.
- Los ejemplos few-shot estabilizan tareas ambiguas.
- El contexto debe estar delimitado.
- Para datos de aplicación, preferir salida estructurada.

---

**Siguiente:** [Módulo 06 — Salida estructurada →](06-structured-output.md)
