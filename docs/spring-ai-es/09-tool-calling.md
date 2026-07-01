# Módulo 09 — Tool Calling

> `@Tool` · `ToolCallback` · funciones · APIs externas

## 1. Qué es tool calling

**Tool calling** permite que un modelo solicite la ejecución de funciones controladas por la aplicación. El modelo decide cuándo necesita una herramienta; la aplicación ejecuta código Java y devuelve el resultado al modelo.

Casos típicos:

- Consultar una base de datos.
- Llamar una API externa.
- Calcular valores.
- Buscar documentos.
- Ejecutar acciones permitidas.

## 2. Flujo de ejecución

```text
Usuario pregunta
  -> modelo detecta necesidad de herramienta
  -> Spring AI ejecuta método Java
  -> resultado vuelve al modelo
  -> modelo responde al usuario
```

## 3. Definir herramientas con `@Tool`

```java
@Component
public class CalculatorTools {

    @Tool(description = "Add two numbers")
    public double add(double a, double b) {
        return a + b;
    }

    @Tool(description = "Divide two numbers")
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
}
```

## 4. Parámetros

```java
@Tool(description = "Search documentation by keyword")
public List<String> searchDocs(
    @ToolParam(description = "Keyword to search for") String keyword
) {
    return documentationService.search(keyword);
}
```

Las descripciones son importantes: el modelo las usa para decidir si llama la herramienta y con qué argumentos.

## 5. Registrar tools en `ChatClient`

```java
ChatClient client = builder
    .defaultTools(calculatorTools, documentationTools)
    .build();
```

O por llamada:

```java
String answer = chatClient.prompt()
    .user("What is 25 * 4?")
    .tools(calculatorTools)
    .call()
    .content();
```

## 6. `ToolCallback`

Para control programático:

```java
ToolCallback callback = MethodToolCallback.builder()
    .toolDefinition(ToolDefinition.builder()
        .name("currentTime")
        .description("Return current server time")
        .inputSchema("{}")
        .build())
    .toolMethod(CurrentTimeTools.class.getMethod("currentTime"))
    .toolObject(new CurrentTimeTools())
    .build();
```

## 7. Contexto de herramientas

La aplicación puede pasar contexto adicional, como usuario autenticado, locale o tenant. Ese contexto no debería depender de argumentos generados libremente por el modelo.

Buenas prácticas:

- Validar permisos en la herramienta.
- No confiar en argumentos del modelo para autorización.
- Registrar auditoría de acciones sensibles.
- Manejar errores de forma explícita.

## 8. Seguridad

Tool calling expone capacidades reales. Aplicar controles:

- Lista explícita de herramientas permitidas.
- Validación fuerte de parámetros.
- Timeouts y rate limits.
- Separación entre herramientas de lectura y escritura.
- Confirmación humana para acciones críticas.
- Sanitización de datos externos.

## 9. Práctica opcional

Crear herramientas:

- `add`, `subtract`, `multiply`, `divide`.
- `searchDocs(String keyword)`.
- `getWeather(String city)` usando un servicio simulado.

Exponer un endpoint `/tools/ask` que permita al modelo usar esas herramientas.

## 10. Ideas clave

- Las tools conectan lenguaje natural con código real.
- Las descripciones guían al modelo.
- La aplicación mantiene control y seguridad.
- Tool calling es una pieza central para agentes.

---

**Siguiente:** [Módulo 10 — Advisors →](10-advisors.md)
