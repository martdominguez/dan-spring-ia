# Introduccion al curso y al proyecto

## Objetivo

Este documento funciona como indice general de la documentacion educativa de `book-intelligence-service`. El objetivo del proyecto es agregar capacidades de inteligencia alrededor de un catalogo personal de libros: extraccion de metadata, enriquecimiento por ISBN, generacion de tags y resumenes, busqueda semantica, recomendaciones, planes de lectura y exposicion de herramientas MCP.

## Explicacion conceptual

En una arquitectura de microservicios conviene separar el dominio transaccional estable de las capacidades experimentales o costosas. El catalogo de libros, autores, editoriales, categorias y tags vive en `book-catalog-service`. Ese servicio es la fuente de verdad porque persiste datos en PostgreSQL, valida reglas de negocio del catalogo y ofrece una API REST para consultar y modificar libros.

`book-intelligence-service` no reemplaza al catalogo: lo complementa. Su responsabilidad es leer datos del catalogo, procesar archivos, consultar APIs externas y usar modelos de IA cuando aportan valor. Esta separacion evita mezclar persistencia critica con workflows que pueden depender de internet, de un modelo local, de un proveedor cloud o de formatos de archivo imperfectos.

## Como se aplica en este proyecto

`book-intelligence-service`:

- Extrae metadata de PDF y EPUB usando estrategias en `metadata/`.
- Detecta, normaliza y valida ISBN con `IsbnUtils`.
- Enriquece datos desde Open Library y Google Books.
- Usa Spring AI para chat, embeddings y MCP.
- Consulta `book-catalog-service` por HTTP mediante `CatalogClient`.
- Expone endpoints REST y tools MCP sobre los mismos servicios de aplicacion.

No tiene estas responsabilidades:

- No es la fuente de verdad de libros.
- No accede directamente a la base de datos del catalogo.
- No decide reglas transaccionales como crear autores, categorias o editoriales.
- No debe inventar libros inexistentes en el catalogo cuando recomienda o arma planes de lectura.

## Tecnologias

- Java 21 y Spring Boot 3.5.x.
- Spring Web, WebFlux `WebClient`, Actuator y Bean Validation.
- Spring AI con Ollama por defecto y APIs OpenAI-compatible opcionales.
- Spring AI MCP Server.
- PDFBox para PDF y lectura de OPF dentro de EPUB.
- Docker multi-stage y Docker Compose.
- JUnit 5, Mockito, WireMock-ready y Testcontainers-ready.

## Conceptos que se aprenden

El curso recorre microservicios, configuracion externa, clientes HTTP, metadata extraction, ISBN, APIs externas, prompts, salida estructurada, embeddings, busqueda semantica, RAG, MCP, OpenAPI, Docker y testing de sistemas que integran IA.

## Arquitectura general

```mermaid
flowchart TD
    UI[Next.js Frontend] --> INT[book-intelligence-service]
    UI --> CAT[book-catalog-service]

    INT --> CAT
    INT --> OL[Open Library API]
    INT --> GB[Google Books API]
    INT --> OLLAMA[Ollama Local LLM]
    INT --> VS[Vector Store / in-memory actual]
    INT --> MCP[MCP Server]

    CAT --> DB[(PostgreSQL)]
```

## Mapa de la documentacion

- `01-arquitectura`: limites, microservicios, integracion con catalogo y configuracion.
- `02-metadata`: PDF, EPUB, ISBN y enriquecimiento externo.
- `03-spring-ai`: Spring AI, `ChatClient`, prompts, Ollama y APIs compatibles.
- `04-semantic-search-rag`: embeddings, vector store, busqueda semantica, RAG y recomendaciones.
- `05-mcp`: MCP, servidor Spring AI, tools y conexion con Codex.
- `06-api-rest`: endpoints, DTOs, validacion, errores y Swagger.
- `07-docker`: Dockerfile, Compose, Ollama y conexion entre servicios.
- `08-testing`: estrategia, unit tests, integracion y mocks.
- `09-labs`: practicas paso a paso.

## Roadmap sugerido

1. Estudiar arquitectura y limites entre servicios.
2. Ejecutar el lab local y observar `/api/health`.
3. Extraer metadata desde PDF/EPUB y analizar confianza y warnings.
4. Validar ISBN y enriquecer con APIs externas.
5. Configurar Ollama y probar tags/resumenes.
6. Comparar busqueda textual con busqueda semantica.
7. Entender RAG y recomendaciones limitadas al catalogo.
8. Exponer las mismas capacidades como tools MCP.
9. Completar tests con mocks de catalogo, APIs externas y modelos.

## Buenas practicas

- Mantener `book-catalog-service` como fuente de verdad.
- Usar DTOs y no entidades internas entre servicios.
- Configurar URLs, modelos y timeouts con variables de entorno.
- Tratar respuestas de IA y APIs externas como sugerencias validables.
- Disenar fallbacks observables para escenarios sin modelo o sin internet.

## Errores comunes

- Conectar este servicio directamente a la base de datos del catalogo.
- Confiar ciegamente en metadata embebida de PDF.
- Permitir que un LLM invente libros que no existen en el catalogo.
- Ejecutar tests que dependen de internet o de un modelo local real.
- Olvidar diferencias de red entre ejecucion local y Docker.

## Preguntas de repaso

1. Por que `book-catalog-service` es la fuente de verdad?
2. Que riesgo aparece si `book-intelligence-service` escribe directamente en PostgreSQL?
3. Que capacidades dependen de IA y cuales no?
4. Por que MCP no reemplaza automaticamente a REST?

## Ejercicios sugeridos

1. Dibujar el flujo de una consulta de recomendaciones desde el frontend.
2. Identificar en el codigo todos los lugares donde se llama al catalogo.
3. Proponer una evolucion para persistir embeddings sin mover la fuente de verdad.
