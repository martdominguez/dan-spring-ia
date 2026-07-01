# 07.03 - Frontend tests

## Estado actual

El frontend tiene verificacion por:

```bash
cd frontend
npm run lint
npm run build
```

No hay suite de tests unitarios/e2e implementada. Esto es `pendiente`.

## Que conviene agregar

### Unit/component tests

Herramientas sugeridas:

- Vitest
- React Testing Library
- Testing Library User Event

Casos:

- `BookForm`: validaciones Zod y aceptacion de sugerencias IA.
- `EntityManager`: crear/editar/borrar entidades.
- `ImportWizard`: flujo upload -> metadata -> enrichment -> confirmacion.
- `AssistantWorkspace`: render de mensajes, markdown y tool parts.

### E2E

Herramienta sugerida:

- Playwright

Flujos:

1. Crear autor/editorial/categoria/tag.
2. Crear libro.
3. Editar libro.
4. Buscar libro.
5. Importar metadata.
6. Usar acciones IA del formulario.
7. Usar chat `/assistant` con mock de `/api/chat`.

## Mocking recomendado

- Mockear `book-catalog-service` y `book-intelligence-service` con MSW o Playwright route interception.
- Mockear `/api/chat` para no depender de OpenAI en CI.
- Usar fixtures de respuestas `Page<T>` del catalogo.

## CI sugerido

```bash
npm ci
npm run lint
npm run build
npm test
npm run test:e2e
```

Los dos ultimos comandos son pendientes porque no existen scripts todavia.
