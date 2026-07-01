# Vector store

## Objetivo

Explicar que es un vector store y cual es la diferencia entre la version actual in-memory y alternativas persistentes.

## Explicacion conceptual

Un vector store almacena embeddings junto con metadata. Permite buscar rapidamente los vectores mas cercanos a una consulta. En aplicaciones pequenas se puede calcular en memoria; en catalogos grandes conviene usar motores especializados como pgvector, Qdrant, Weaviate o Pinecone.

La decision depende de volumen, frecuencia de cambios, latencia requerida y operaciones disponibles.

## Como se aplica en este proyecto

La version actual no usa un vector store persistente. `SemanticSearchService` obtiene todos los libros desde el catalogo, genera embeddings en el momento, calcula similitud y devuelve los 10 mejores.

Esto es aceptable para docencia y catalogos chicos. Es una siguiente evolucion persistir embeddings y refrescarlos cuando cambia el catalogo.

```mermaid
flowchart TD
    CAT[Catalogo] --> ALL[Todos los libros]
    ALL --> EMB[Embeddings al vuelo]
    Q[Consulta] --> QEMB[Embedding consulta]
    EMB --> RANK[Ranking in-memory]
    QEMB --> RANK
```

## Buenas practicas

- Empezar simple si el catalogo es chico.
- Documentar limites de escalabilidad.
- Persistir modelo y version junto a cada embedding.
- Recalcular embeddings cuando cambia el texto del libro.

## Errores comunes

- Introducir infraestructura compleja antes de necesitarla.
- No guardar metadata suficiente para reconstruir contexto.
- Mezclar embeddings de modelos o versiones distintas.

## Preguntas de repaso

1. Que problema resuelve un vector store?
2. Por que la implementacion actual recalcula embeddings?
3. Cuando convendria migrar a pgvector o Qdrant?

## Ejercicios sugeridos

1. Disenar una tabla `book_embeddings` como roadmap.
2. Estimar costo de recalcular embeddings para 100, 10.000 y 1.000.000 libros.
