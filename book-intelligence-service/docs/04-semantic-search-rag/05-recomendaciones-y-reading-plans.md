# Recomendaciones y reading plans

## Objetivo

Estudiar como recomendar libros y generar planes de lectura usando solo datos del catalogo.

## Explicacion conceptual

Una recomendacion responsable debe explicar por que un libro fue elegido y no inventar datos. Puede usar metadata, categorias, tags, descripcion, rating y embeddings. Un reading plan agrega orden, tiempo estimado y foco pedagogico.

Ordenar por dificultad requiere datos de dificultad o inferencia controlada. Si esos datos no existen, debe aclararse que el orden es heuristico.

## Como se aplica en este proyecto

`RecommendationService.recommend(prompt)` usa busqueda semantica, filtra scores positivos y devuelve hasta 5 libros. `readingPlan(...)` arma una consulta con objetivo, nivel y categorias preferidas, selecciona hasta 6 libros y crea semanas.

La razon actual es simple y deterministica. Como evolucion, se podria usar IA para redactar justificaciones mas utiles, siempre partiendo de libros recuperados.

## Diagrama

```mermaid
flowchart LR
    GOAL[Objetivo de aprendizaje] --> SEARCH[Busqueda semantica]
    SEARCH --> TOP[Libros candidatos]
    TOP --> REC[Recomendaciones]
    TOP --> PLAN[Plan semanal]
```

## Buenas practicas

- Recomendar solo libros presentes en `book-catalog-service`.
- Devolver razon por recomendacion.
- Separar ranking semantico de explicacion textual.
- Usar categorias y tags para aumentar precision.

## Errores comunes

- Pedir al modelo "recomienda libros" sin contexto.
- Ordenar por dificultad si no existe esa informacion.
- No explicar por que se eligio un libro.
- Mezclar recomendaciones externas con catalogo personal.

## Preguntas de repaso

1. Como se genera hoy una recomendacion?
2. Que datos faltarian para ordenar por dificultad real?
3. Como se podria enriquecer la justificacion sin inventar libros?

## Ejercicios sugeridos

1. Crear un prompt de recomendacion y revisar los `BookMatch`.
2. Agregar una regla que priorice libros con rating mayor.
