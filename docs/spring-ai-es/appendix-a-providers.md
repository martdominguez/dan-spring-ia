# Apéndice A — Guía de proveedores

> Referencia rápida de proveedores de modelos para Spring AI.

## 1. Ollama

Ollama permite ejecutar modelos localmente mediante Docker o instalación nativa. Es la opción más simple para desarrollo sin API keys.

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.2
      embedding:
        options:
          model: nomic-embed-text
```

Dependencia:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

Comandos útiles:

```bash
docker exec -it ollama ollama pull llama3.2
docker exec -it ollama ollama pull nomic-embed-text
docker exec -it ollama ollama list
```

## 2. OpenAI

Proveedor cloud con modelos de chat, embeddings, audio, imagen y moderación.

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4o-mini
      embedding:
        options:
          model: text-embedding-3-small
```

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

## 3. Azure OpenAI

Útil en entornos que ya usan Azure y requieren control enterprise.

```yaml
spring:
  ai:
    azure:
      openai:
        api-key: ${AZURE_OPENAI_API_KEY}
        endpoint: ${AZURE_OPENAI_ENDPOINT}
        chat:
          options:
            deployment-name: ${AZURE_OPENAI_CHAT_DEPLOYMENT}
```

## 4. Anthropic

Proveedor de modelos Claude, con buen desempeño en tareas de razonamiento y contexto largo.

```yaml
spring:
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY}
      chat:
        options:
          model: claude-3-5-sonnet-latest
```

## 5. Amazon Bedrock

Bedrock ofrece acceso administrado a varios modelos desde AWS.

```yaml
spring:
  ai:
    bedrock:
      aws:
        region: us-east-1
```

Consideraciones:

- Requiere credenciales AWS.
- Los modelos disponibles dependen de región y permisos.
- Conviene integrar con IAM y configuración estándar de AWS SDK.

## 6. Google / Vertex AI

Adecuado para organizaciones que trabajan sobre Google Cloud.

Consideraciones:

- Requiere proyecto GCP.
- Autenticación mediante service account o credenciales de entorno.
- Verificar región y modelo disponible.

## 7. Mistral

Proveedor cloud con modelos de chat y embeddings.

```yaml
spring:
  ai:
    mistralai:
      api-key: ${MISTRAL_API_KEY}
```

## 8. Stability AI

Proveedor orientado a generación de imágenes.

```yaml
spring:
  ai:
    stabilityai:
      api-key: ${STABILITY_API_KEY}
```

## 9. Selección de proveedor

| Criterio | Recomendación |
|----------|---------------|
| Desarrollo local | Ollama |
| Mejor calidad general | Proveedor cloud moderno |
| Datos sensibles | Evaluar local o cloud con controles enterprise |
| Multimodalidad | OpenAI, Azure OpenAI u otro proveedor compatible |
| Integración AWS | Bedrock |
| Integración Azure | Azure OpenAI |
| Costo controlado | Medir tokens y comparar modelos pequeños |

## 10. Buenas prácticas

- Externalizar API keys con variables de entorno o secretos.
- No commitear credenciales.
- Definir timeouts.
- Medir tokens y latencia por proveedor.
- Mantener una capa de configuración para cambiar modelos.
- Probar prompts al cambiar de proveedor: la portabilidad no implica respuestas idénticas.
