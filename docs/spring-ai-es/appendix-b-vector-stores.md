# Apéndice B — Guía de vector stores

> Referencia rápida de bases vectoriales compatibles con Spring AI.

## 1. PGvector

PGvector agrega tipo vectorial e índices de similitud a PostgreSQL. Es una excelente opción cuando ya se usa PostgreSQL.

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg17
    environment:
      POSTGRES_DB: springai
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
    ports:
      - "5432:5432"
```

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    vectorstore:
      pgvector:
        initialize-schema: true
        dimensions: 768
```

Ventajas:

- Transacciones y SQL.
- Operación conocida para equipos con PostgreSQL.
- Buen punto de partida para RAG.

## 2. Redis

Redis puede funcionar como vector store con Redis Stack.

```yaml
services:
  redis:
    image: redis/redis-stack:latest
    ports:
      - "6379:6379"
      - "8001:8001"
```

Ventajas:

- Baja latencia.
- Sencillo para desarrollo.
- Útil cuando Redis ya forma parte de la arquitectura.

## 3. Chroma

Chroma es frecuente para prototipos y experimentación local.

```yaml
services:
  chroma:
    image: chromadb/chroma
    ports:
      - "8000:8000"
```

Ventajas:

- Fácil de levantar.
- API orientada a embeddings.
- Buena opción para pruebas rápidas.

## 4. Milvus

Milvus es una base vectorial dedicada para escala alta.

Ventajas:

- Diseñada para grandes volúmenes vectoriales.
- Índices avanzados.
- Ecosistema especializado.

Consideraciones:

- Operación más compleja.
- Requiere dimensionamiento adecuado.

## 5. Pinecone

Pinecone es un servicio administrado de búsqueda vectorial.

Ventajas:

- Menor carga operativa.
- Escalado administrado.
- API enfocada en vectores.

Consideraciones:

- Servicio externo.
- Costos por uso.
- Gestión de credenciales y región.

## 6. Weaviate

Weaviate combina almacenamiento vectorial con capacidades semánticas.

Ventajas:

- Esquemas ricos.
- APIs semánticas.
- Puede desplegarse administrado o self-hosted.

## 7. Neo4j

Neo4j permite combinar grafos con búsqueda vectorial.

Útil cuando:

- Las relaciones entre entidades son tan importantes como la similitud textual.
- Se necesita navegación por grafo y recuperación semántica.

## 8. Cassandra

Cassandra puede ser adecuada cuando ya existe infraestructura distribuida basada en esa tecnología.

Ventajas:

- Escala horizontal.
- Alta disponibilidad.

Consideraciones:

- Modelado de datos más exigente.
- Operación distribuida.

## 9. Criterios de elección

| Criterio | Opción habitual |
|----------|-----------------|
| Ya uso PostgreSQL | PGvector |
| Desarrollo local simple | Chroma o PGvector |
| Baja latencia con Redis existente | Redis |
| Escala vectorial dedicada | Milvus |
| Servicio administrado | Pinecone o Weaviate Cloud |
| Relaciones complejas | Neo4j |

## 10. Índices y métricas

Métricas comunes:

- Cosine similarity.
- Dot product.
- Euclidean distance.

Índices comunes:

- HNSW.
- IVF.
- Índices específicos del proveedor.

La combinación correcta depende de modelo de embeddings, volumen de datos, latencia esperada y precisión requerida.

## 11. Buenas prácticas

- Registrar modelo de embeddings y dimensión usados para cada índice.
- Guardar metadata de fuente, versión y permisos.
- Evaluar `topK`, filtros y umbrales con datos reales.
- Reindexar cuando cambia el modelo de embeddings.
- Separar ambientes de prueba y producción.
- Medir recuperación, no solo latencia.
