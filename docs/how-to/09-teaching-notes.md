# 09 - Notas docentes

## Objetivo didactico

La plataforma permite ensenar:

- CRUD REST con Spring Boot.
- Persistencia relacional con PostgreSQL, JPA y Flyway.
- Validacion de datos en varias capas.
- Documentacion OpenAPI.
- Microservicios y contratos.
- Frontend moderno con Next.js App Router.
- Server Components y Server Actions.
- IA como asistencia revisable.
- Spring AI, embeddings y fallbacks.
- AI SDK con streaming y tool calling.
- MCP como interfaz para clientes externos.
- Docker y despliegue por servicios.

## Secuencia sugerida de clases

1. Ejecutar la plataforma completa.
2. Explorar CRUD del catalogo desde Swagger.
3. Explorar CRUD desde el frontend.
4. Inspeccionar la base PostgreSQL.
5. Revisar Flyway y entidades JPA.
6. Agregar un endpoint simple al catalogo.
7. Agregar una validacion nueva.
8. Ver manejo de errores con `ProblemDetail`.
9. Importar metadata PDF/EPUB.
10. Configurar Ollama.
11. Probar tags, resumenes y recomendaciones.
12. Inspeccionar tool calls en `/assistant`.
13. Discutir MCP y clientes externos.
14. Containerizar y discutir redes Docker.

## Labs sugeridos

### Lab 1 - Levantar catalogo

- Iniciar PostgreSQL.
- Ejecutar `book-catalog-service`.
- Crear libro desde Swagger.

### Lab 2 - Agregar validacion

- Agregar una regla a `BookRequest`.
- Agregar test.
- Ver respuesta `ProblemDetail`.

### Lab 3 - Search con Specifications

- Revisar `BookSpecifications`.
- Agregar filtro por `readingStatus`.
- Exponerlo en `/api/books/search`.

### Lab 4 - Importacion

- Subir PDF/EPUB.
- Revisar confidence score y warnings.
- Enriquecer por ISBN.
- Guardar como libro.

### Lab 5 - Ollama

- Descargar modelos.
- Probar tags y resumen.
- Apagar Ollama y observar fallback.

### Lab 6 - AI SDK tools

- Enviar prompt: `I want to learn Kubernetes.`
- Observar tool execution.
- Revisar `app/api/chat/route.js`.
- Discutir por que el LLM no accede a la base.

### Lab 7 - MCP

- Revisar `BookIntelligenceTools`.
- Comparar MCP tools con AI SDK tools.
- Discutir casos de uso para IDEs/agentes externos.

## Preguntas para estudiantes

- Por que `book-catalog-service` debe ser la fuente de verdad?
- Que riesgos hay si la IA guarda datos directamente?
- Donde conviene validar: frontend, backend o base?
- Que ventajas trae Flyway frente a `ddl-auto=create`?
- Que implica que `Page<T>` sea parte del contrato?
- Como se probaria una integracion con Open Library sin llamar a internet?
- Que diferencia hay entre busqueda textual y semantica?
- Por que un fallback deterministico ayuda en proyectos docentes?
- Que permisos deberia tener una tool de IA?

## Extensiones propuestas

- Crear Compose raiz integrado.
- Corregir contrato entre inteligencia y catalogo.
- Agregar endpoint `GET /api/books/isbn/{isbn}`.
- Agregar autenticacion.
- Agregar vector store real.
- Agregar tests frontend.
- Agregar memoria de chat.
- Agregar seleccion de proveedor IA.
- Agregar voz y vision.
- Agregar pipelines agenticos con aprobacion humana.

## Mensaje central

La arquitectura muestra una regla importante: la IA puede sugerir, buscar y explicar, pero el sistema transaccional conserva el control de los datos. Esa separacion hace que el proyecto sea mantenible, auditable y apto para ensenanza.
