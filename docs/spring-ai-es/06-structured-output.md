# Módulo 06 — Salida estructurada

> POJOs · records · conversores · JSON Schema · validación

## 1. Por qué usar salida estructurada

Los modelos generan texto, pero las aplicaciones necesitan datos confiables. La salida estructurada permite convertir una respuesta en objetos Java tipados.

Casos típicos:

- Clasificación.
- Extracción de entidades.
- Resúmenes con campos fijos.
- Decisiones de routing.
- Generación de configuraciones.

## 2. `entity(Class)`

La forma más directa:

```java
record MovieRecommendation(String title, String reason, int year) {}

MovieRecommendation recommendation = chatClient.prompt()
    .user("Recommend one science fiction movie from the 1990s")
    .call()
    .entity(MovieRecommendation.class);
```

Spring AI instruye al modelo para producir un formato compatible y convierte la respuesta.

## 3. Records como DTOs

Los records son ideales para respuestas inmutables:

```java
record SupportTicket(
    String category,
    String priority,
    String summary,
    List<String> nextActions
) {}
```

## 4. Conversores incluidos

| Conversor | Uso |
|-----------|-----|
| `BeanOutputConverter<T>` | Mapear a POJO o record |
| `MapOutputConverter` | Obtener `Map<String, Object>` |
| `ListOutputConverter` | Obtener listas |

```java
BeanOutputConverter<SupportTicket> converter =
    new BeanOutputConverter<>(SupportTicket.class);

String format = converter.getFormat();
```

El formato puede insertarse en el prompt para guiar al modelo.

## 5. JSON Schema

Para estructuras complejas, JSON Schema ayuda a describir campos, tipos y restricciones.

```java
record ProductReview(
    String product,
    int rating,
    List<String> pros,
    List<String> cons
) {}
```

Spring AI puede generar instrucciones de formato a partir del tipo Java.

## 6. Validación

La conversión no reemplaza validación de dominio. Validar después de parsear:

```java
if (result.rating() < 1 || result.rating() > 5) {
    throw new IllegalArgumentException("rating out of range");
}
```

También se pueden usar anotaciones Bean Validation en clases compatibles:

```java
record Review(
    @NotBlank String title,
    @Min(1) @Max(5) int rating
) {}
```

## 7. Manejo de errores

Errores frecuentes:

- JSON inválido.
- Campos faltantes.
- Tipos incompatibles.
- Valores fuera de rango.
- Respuesta que incluye texto adicional.

Estrategias:

- Reducir temperatura.
- Reforzar instrucciones de formato.
- Reintentar con feedback del error.
- Validar con Bean Validation.
- Mantener esquemas simples.

## 8. Ejemplo completo

```java
record Classification(String label, double confidence, String rationale) {}

Classification result = chatClient.prompt()
    .system("Classify technical support requests.")
    .user("""
        Request:
        My Docker container starts but the app cannot connect to PostgreSQL.

        Labels: DOCKER, DATABASE, SPRING, OTHER.
        """)
    .call()
    .entity(Classification.class);
```

## 9. Buenas prácticas

- Usar records pequeños y explícitos.
- Evitar estructuras profundamente anidadas si no son necesarias.
- Validar valores de negocio después de convertir.
- Versionar contratos de salida cuando se consumen por otras capas.
- Crear tests con ejemplos reales.

## 10. Ideas clave

- La salida estructurada convierte texto generativo en contratos de aplicación.
- `entity(Class)` cubre muchos casos.
- Los conversores dan control fino sobre formato.
- La validación sigue siendo responsabilidad de la aplicación.

---

**Siguiente:** [Módulo 07 — Embeddings y bases vectoriales →](07-embeddings-vector-databases.md)
