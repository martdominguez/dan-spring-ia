# Configuracion externa y perfiles

## Objetivo

Entender como se configuran URLs, modelos, timeouts y limites de upload sin recompilar la aplicacion.

## Explicacion conceptual

La configuracion externa permite que el mismo artefacto se ejecute en ambientes diferentes. En cloud-native, la imagen Docker no deberia contener URLs fijas, secretos ni modelos hardcodeados. Spring Boot resuelve propiedades desde `application.yml`, variables de entorno, argumentos de linea de comandos y perfiles.

## Como se aplica en este proyecto

`application.yml` define valores por defecto con expresiones como:

```yaml
server:
  port: ${SERVER_PORT:8081}

book-intelligence:
  catalog:
    base-url: ${BOOK_CATALOG_SERVICE_URL:http://book-catalog-service:8080}
  http:
    connect-timeout: 2s
    read-timeout: 5s
```

`BookIntelligenceProperties` agrupa propiedades tipadas y validadas. Esto evita acceder a strings sueltos desde todo el codigo.

```mermaid
flowchart LR
    ENV[Variables de entorno] --> YML[application.yml]
    YML --> PROPS[BookIntelligenceProperties]
    PROPS --> CLIENTS[WebClient y servicios]
```

## Buenas practicas

- Usar variables de entorno para URLs, modelos y secretos.
- Validar propiedades obligatorias con Bean Validation.
- Mantener timeouts bajos para integraciones externas.
- Definir defaults utiles para Docker y sobreescribirlos localmente.

## Errores comunes

- Poner `localhost` como default dentro de Docker.
- Dejar `OPENAI_API_KEY` obligatoria si se usa Ollama por defecto.
- No documentar `host.docker.internal` para Ollama.
- Confundir perfil Spring con variable de entorno: resuelven problemas distintos.

## Preguntas de repaso

1. Que valor toma `SERVER_PORT` si no se define?
2. Por que `BookIntelligenceProperties` es mejor que leer `Environment` en cada clase?
3. Que cambia entre `OLLAMA_BASE_URL=http://localhost:11434` y `http://host.docker.internal:11434`?

## Ejercicios sugeridos

1. Ejecutar el servicio con `SERVER_PORT=9091`.
2. Cambiar `MAX_UPLOAD_SIZE` y probar un archivo que exceda el limite.
