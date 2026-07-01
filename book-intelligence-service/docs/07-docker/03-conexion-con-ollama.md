# Conexion con Ollama desde Docker

## Objetivo

Resolver los problemas tipicos de red al conectar un contenedor con Ollama ejecutandose en el host.

## Explicacion conceptual

Dentro de un contenedor, `localhost` apunta al propio contenedor, no a la maquina host. Por eso una aplicacion en Docker no alcanza Ollama en el host usando `http://localhost:11434`. Docker Desktop provee `host.docker.internal`; en Linux puede requerir `host-gateway`.

## Como se aplica en este proyecto

El default de `OLLAMA_BASE_URL` en Docker es:

```bash
http://host.docker.internal:11434
```

Fuera de Docker, se recomienda:

```bash
OLLAMA_BASE_URL=http://localhost:11434
```

## Diagrama

```mermaid
flowchart LR
    CONTAINER[book-intelligence container] --> HOSTDNS[host.docker.internal]
    HOSTDNS --> OLLAMA[Ollama en host :11434]
```

## Buenas practicas

- Probar `ollama list` antes de levantar el servicio.
- Confirmar que el modelo de chat y embedding existen.
- Mantener timeouts razonables.
- Documentar diferencias por sistema operativo.

## Errores comunes

- Usar `localhost` dentro del contenedor.
- No descargar `nomic-embed-text`.
- Usar un modelo inexistente en `OLLAMA_CHAT_MODEL`.
- Interpretar fallback hash como exito completo de embeddings.

## Preguntas de repaso

1. A que apunta `localhost` dentro de un contenedor?
2. Que rol cumple `host.docker.internal`?
3. Que ocurre si Ollama no esta disponible?

## Ejercicios sugeridos

1. Apagar Ollama y observar el fallback en tags/semantic search.
2. Probar un modelo distinto y medir latencia.
