# Busqueda semantica

## Objetivo

Entender la diferencia entre busqueda textual tradicional y busqueda por significado.

## Explicacion conceptual

La busqueda textual compara terminos exactos o parciales. Es rapida y explicable, pero falla cuando el usuario usa sinonimos. La busqueda semantica transforma consulta y documentos en embeddings y compara similitud.

Para libros, un documento embebible puede combinar titulo, autores, descripcion, categorias y tags. Esa combinacion aparece en `CatalogBook.searchableText()`.

## Como se aplica en este proyecto

`SemanticSearchService`:

1. Genera embedding de la consulta.
2. Obtiene libros desde `CatalogClient.getAllBooksForIntelligence()`.
3. Genera embedding de `book.searchableText()`.
4. Calcula similitud coseno.
5. Ordena y limita a 10 resultados.

## Fragmento orientativo

```java
double score = embeddingService.cosine(
    queryEmbedding,
    embeddingService.embed(book.searchableText())
);
```

## Diagrama

```mermaid
flowchart LR
    QUERY[Consulta natural] --> QE[Vector consulta]
    BOOK[CatalogBook.searchableText] --> BE[Vector libro]
    QE --> COS[Cosine]
    BE --> COS
    COS --> MATCH[BookMatch]
```

## Buenas practicas

- Explicar por que un libro fue seleccionado.
- Limitar resultados y ordenar por score.
- Combinar semantica con filtros cuando existan.
- Evaluar resultados con consultas reales de estudiantes.

## Errores comunes

- Usar solo el titulo como documento embebible.
- Ocultar score y explicacion.
- Tratar el orden como verdad absoluta.
- No considerar idioma de los textos.

## Preguntas de repaso

1. Que campos usa `searchableText()`?
2. Por que una consulta sin palabras exactas puede encontrar resultados?
3. Que limita la busqueda actual?

## Ejercicios sugeridos

1. Crear cinco consultas y comparar resultados esperados.
2. Agregar filtros por categoria como siguiente evolucion.
