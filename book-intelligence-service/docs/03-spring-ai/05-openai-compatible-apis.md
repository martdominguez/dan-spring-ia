# APIs OpenAI-compatible

## Objetivo

Explicar como el servicio puede cambiar de Ollama a proveedores compatibles con OpenAI.

## Explicacion conceptual

Muchas plataformas exponen APIs compatibles con el contrato de OpenAI. Spring AI permite configurar modelos de chat y embeddings usando propiedades. Esto facilita migrar entre proveedor local y cloud, pero no elimina diferencias de calidad, limites, costo o modelos disponibles.

La regla importante es no hardcodear proveedor en el codigo de negocio. El servicio deberia depender de abstracciones (`ChatClient`, `EmbeddingModel`) y dejar la seleccion a configuracion.

## Como se aplica en este proyecto

El `pom.xml` incluye `spring-ai-starter-model-openai`, pero la auto-configuracion OpenAI se excluye por defecto para que la app arranque sin API key.

Variables relevantes:

```bash
OPENAI_API_KEY=
OPENAI_ENABLED=false
OPENAI_CHAT_MODEL=gpt-4.1-mini
OPENAI_EMBEDDING_MODEL=text-embedding-3-small
SPRING_AUTOCONFIGURE_EXCLUDE=...
```

Para usar proveedor cloud hay que proveer clave, habilitar OpenAI y ajustar exclusiones de autoconfiguracion.

## Diagrama

```mermaid
flowchart TD
    CODE[Codigo de negocio] --> SPRINGAI[Spring AI abstractions]
    SPRINGAI --> OLLAMA[Ollama local]
    SPRINGAI --> OPENAI[OpenAI-compatible provider]
```

## Buenas practicas

- Guardar API keys fuera del repositorio.
- Separar modelo de chat y modelo de embeddings.
- Tener tests que no llamen al proveedor real.
- Medir costo por flujo antes de produccion.

## Errores comunes

- Subir una API key al repo.
- Habilitar dos proveedores incompatibles sin entender autoconfiguracion.
- Suponer que un prompt funciona igual en todos los modelos.
- Cambiar proveedor sin revalidar salida estructurada.

## Preguntas de repaso

1. Que variables controlan OpenAI en este proyecto?
2. Por que esta deshabilitado por defecto?
3. Que pruebas habria que repetir al cambiar proveedor?

## Ejercicios sugeridos

1. Documentar un perfil `openai` como siguiente evolucion.
2. Crear un test con `StructuredAiClient` mockeado.
