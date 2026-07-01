# Como conectar Codex como cliente MCP

## Objetivo

Describir el flujo conceptual para conectar un cliente como Codex al servidor MCP del servicio.

## Explicacion conceptual

Un cliente MCP necesita conocer como iniciar o alcanzar el servidor, que transporte usar y que tools estan disponibles. En un entorno local, normalmente se ejecuta el backend y luego se registra su servidor MCP en la configuracion del cliente.

Los detalles exactos pueden variar segun la version del cliente MCP. Este documento explica el modelo mental y deja como ejercicio adaptar la configuracion concreta.

## Como se aplica en este proyecto

Pasos generales:

1. Ejecutar `book-catalog-service`.
2. Ejecutar `book-intelligence-service` con acceso al catalogo y al modelo si corresponde.
3. Verificar `/api/health`.
4. Configurar Codex para descubrir el MCP server publicado por Spring AI.
5. Probar tools de solo lectura como `searchBooks` y `findBookByIsbn`.

## Diagrama

```mermaid
flowchart LR
    CODEX[Codex] --> MCP[MCP endpoint del servicio]
    MCP --> TOOLS[BookIntelligenceTools]
    TOOLS --> CAT[book-catalog-service]
    TOOLS --> AI[Ollama/OpenAI si aplica]
```

## Buenas practicas

- Empezar con tools de solo lectura.
- Revisar logs del backend durante pruebas.
- No exponer el servidor MCP publicamente sin autenticacion.
- Documentar variables de entorno usadas para levantar el servicio.

## Errores comunes

- Conectar Codex antes de iniciar el backend.
- Olvidar que algunas tools dependen del catalogo.
- Probar recomendaciones con catalogo vacio.
- Exponer tools con datos sensibles.

## Preguntas de repaso

1. Que servicios deben estar levantados antes de probar MCP?
2. Por que conviene empezar con `searchBooks`?
3. Que riesgos aparecen al publicar MCP fuera de localhost?

## Ejercicios sugeridos

1. Crear una checklist local de conexion MCP para el curso.
2. Ejecutar una llamada MCP que recomiende libros sobre Spring.
