# Integracion con book-catalog-service

## Objetivo

Estudiar como `book-intelligence-service` obtiene libros existentes y por que esa integracion limita las respuestas de IA al catalogo real.

## Explicacion conceptual

En sistemas con IA, el backend debe controlar el contexto. Si un LLM recibe una pregunta abierta puede responder con conocimiento general o inventar datos. Para recomendaciones sobre una biblioteca personal, primero se recuperan libros del catalogo y despues se ordenan, explican o presentan. Asi el modelo o algoritmo trabaja sobre datos reales.

## Como se aplica en este proyecto

Los casos que necesitan libros reales dependen de `CatalogClient`:

- Deteccion de duplicados en `MetadataSuggestionService`.
- Busqueda semantica en `SemanticSearchService`.
- Recomendaciones y reading plans en `RecommendationService`.
- Tool MCP `findBookByIsbn`.

La implementacion actual de recomendaciones no pide a un LLM que invente una lista. Toma resultados de `SemanticSearchService` y crea razones simples. Esto es deliberado y seguro para una primera version educativa.

```mermaid
flowchart TD
    Q[Prompt del usuario] --> EMB[Embedding de consulta]
    CAT[CatalogClient: GET /api/books] --> BOOKS[CatalogBook]
    BOOKS --> EMB2[Embedding por libro]
    EMB --> SCORE[Cosine similarity]
    EMB2 --> SCORE
    SCORE --> TOP[Top matches]
```

## Fragmento orientativo

```java
semanticSearchService.search(prompt).matches().stream()
    .filter(match -> match.relevanceScore() > 0)
    .limit(5)
    .map(match -> new BookRecommendation(match.book(), "..."))
```

## Buenas practicas

- Traer solo los campos necesarios para inteligencia.
- Evitar respuestas que mezclen libros reales con sugerencias inventadas.
- Documentar claramente que `CatalogBook` es contrato de integracion.
- Configurar `BOOK_CATALOG_SERVICE_URL` por ambiente.

## Errores comunes

- Usar el prompt del usuario directamente contra el LLM sin recuperar catalogo.
- No distinguir entre recomendacion dentro del catalogo y recomendacion general.
- Depender de nombres DNS de Docker cuando se ejecuta localmente.

## Preguntas de repaso

1. Que endpoints del catalogo usa este servicio?
2. Como se evita recomendar libros que no estan cargados?
3. Que cambio haria falta para autenticar llamadas al catalogo?

## Ejercicios sugeridos

1. Revisar `CatalogClient` y anotar que errores transforma.
2. Crear una matriz de ambientes: local, Docker Compose y Kubernetes.
