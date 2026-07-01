# Módulo 13 — Model Context Protocol (MCP)

> Cliente · servidor · herramientas · recursos · transportes

## 1. Qué es MCP

**Model Context Protocol (MCP)** es un protocolo para conectar aplicaciones de IA con herramientas, recursos y prompts externos de forma estandarizada. Permite que clientes y servidores compartan capacidades sin integraciones ad hoc por cada herramienta.

## 2. Arquitectura

```text
AI Application / MCP Client
        |
        | MCP transport
        v
MCP Server
├── Tools
├── Resources
└── Prompts
```

Un servidor MCP expone capacidades. Un cliente MCP las descubre y las utiliza.

## 3. Transportes

| Transporte | Uso |
|------------|-----|
| STDIO | Integración local con procesos |
| SSE | Comunicación HTTP con eventos |
| Streamable HTTP | Transporte HTTP moderno para streaming |

La elección depende de si el servidor corre localmente, como servicio remoto o dentro de la misma infraestructura.

## 4. Cliente MCP en Spring AI

Spring AI permite consumir servidores MCP desde una aplicación Spring Boot. El cliente descubre herramientas externas y las presenta al modelo como tools disponibles.

Configuración conceptual:

```yaml
spring:
  ai:
    mcp:
      client:
        enabled: true
```

El detalle exacto depende del starter y del transporte elegido.

## 5. Servidor MCP

Un servidor MCP puede exponer servicios Spring como herramientas:

```java
@Component
public class DocumentationTools {

    @Tool(description = "Search technical documentation")
    public List<String> searchDocs(
        @ToolParam(description = "Search keyword") String keyword) {
        return docsService.search(keyword);
    }
}
```

## 6. Herramientas, recursos y prompts

| Elemento | Descripción |
|----------|-------------|
| Tool | Acción invocable con argumentos |
| Resource | Contenido legible por el cliente |
| Prompt | Plantilla o instrucción reutilizable |

## 7. Cuándo usar MCP

Usar MCP cuando:

- Varias aplicaciones deben compartir las mismas herramientas.
- Se quiere desacoplar herramientas del runtime principal.
- Hay capacidades mantenidas por equipos distintos.
- Se necesita interoperabilidad con clientes compatibles.

No hace falta MCP si las herramientas son pocas, internas y simples; `@Tool` local puede ser suficiente.

## 8. Seguridad

- Exponer solo herramientas necesarias.
- Autenticar clientes.
- Autorizar por usuario, tenant o scope.
- Validar argumentos.
- Auditar llamadas.
- Evitar herramientas destructivas sin confirmación externa.

## 9. Ideas clave

- MCP estandariza cómo una app de IA descubre y usa capacidades externas.
- Spring AI puede actuar como cliente y como servidor.
- MCP complementa tool calling; no lo reemplaza.
- La seguridad debe diseñarse en el servidor y en el cliente.

---

**Siguiente:** [Módulo 14 — Observabilidad →](14-observability.md)
