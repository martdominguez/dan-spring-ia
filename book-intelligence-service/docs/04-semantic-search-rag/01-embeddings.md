# Embeddings

## Objetivo

Entender que son los embeddings y por que permiten buscar libros por significado.

## Explicacion conceptual

Un embedding es una representacion numerica de un texto. En vez de comparar palabras exactas, se compara la posicion de textos en un espacio vectorial. Si dos textos hablan de conceptos similares, sus vectores deberian quedar cerca.

Un vector es una lista de numeros. La similitud coseno mide el angulo entre dos vectores: valores cercanos a 1 indican mayor parecido.

## Como se aplica en este proyecto

`EmbeddingService` intenta usar un `EmbeddingModel` de Spring AI. Si no hay modelo disponible o falla, usa un fallback hash de 128 dimensiones. Ese fallback no es semantico real, pero mantiene los endpoints demostrables para clase.

```java
EmbeddingModel model = embeddingModel.getIfAvailable();
if (model != null) {
    return model.embed(text);
}
return hashedEmbedding(text);
```

## Diagrama

```mermaid
flowchart LR
    T1["quiero aprender Spring"] --> E1[Embedding]
    T2["libros de Java y microservicios"] --> E2[Embedding]
    E1 --> C[Cosine similarity]
    E2 --> C
```

## Buenas practicas

- Usar el mismo modelo para consultas y documentos.
- Normalizar texto de entrada.
- Separar embedding de busqueda y presentacion.
- Persistir embeddings si el catalogo crece.

## Errores comunes

- Comparar vectores generados por modelos distintos.
- Confundir fallback hash con busqueda semantica real.
- No manejar texto vacio.
- Recalcular todo en cada request para catalogos grandes.

## Preguntas de repaso

1. Que representa un embedding?
2. Que mide cosine similarity?
3. Por que el fallback hash es educativo pero limitado?

## Ejercicios sugeridos

1. Comparar resultados con Ollama activo e inactivo.
2. Agregar logs de dimension del vector generado.
