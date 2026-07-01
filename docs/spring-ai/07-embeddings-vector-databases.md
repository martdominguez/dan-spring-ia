# Module 07 — Embeddings and Vector Databases

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand embedding dimensionality and similarity metrics
- Use the `EmbeddingModel` API
- Work with the `VectorStore` abstraction across providers
- Apply metadata filtering with SQL-like expressions
- Configure PGvector and Redis vector stores in Docker

---

## 2. Embeddings Deep Dive

### 2.1 What Is an Embedding?

An embedding is a vector (array of floats) that captures the semantic meaning of text:

```
"Machine learning is fascinating" → [0.21, -0.34, 0.87, 0.12, ..., -0.05]
                                                                       ↑
                                                       dimensionality = 768 (Ollama nomic-embed-text)
```

Similar texts produce vectors that are **close** in the vector space:

```
"ML is interesting"                  → [0.20, -0.33, 0.85, 0.11, ..., -0.04]  ← close
"Deep learning is captivating"        → [0.19, -0.31, 0.88, 0.10, ..., -0.03]  ← close
"The weather is sunny today"          → [-0.45, 0.67, 0.01, -0.22, ..., 0.89]  ← far
```

### 2.2 Similarity Metrics

| Metric | Formula | Use Case |
|--------|---------|----------|
| **Cosine Similarity** | $\frac{A \cdot B}{\|A\| \|B\|}$ | Most common; measures angle between vectors |
| **Euclidean (L2)** | $\sqrt{\sum (a_i - b_i)^2}$ | Measures straight-line distance |
| **Dot Product** | $A \cdot B$ | Fast; works if vectors are normalized |

> Most vector stores default to **cosine similarity**. Spring AI lets you configure this per store.

### 2.3 Dimensionality per Provider

| Provider | Model | Dimensions |
|----------|-------|------------|
| Ollama | `nomic-embed-text` | 768 |
| Ollama | `mxbai-embed-large` | 1024 |
| OpenAI | `text-embedding-3-small` | 1536 |
| OpenAI | `text-embedding-3-large` | 3072 |
| Azure OpenAI | `text-embedding-ada-002` | 1536 |

> **Important:** The vector store schema must match the embedding model's dimensionality. If you change embedding models, you must recreate the vector store table/collection.

---

## 3. The EmbeddingModel API

```java
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    // Embed a single string
    public float[] embed(String text) {
        return embeddingModel.embed(text);
    }

    // Embed multiple strings (batch)
    public List<float[]> embedBatch(List<String> texts) {
        EmbeddingResponse response = embeddingModel.embedForResponse(texts);
        return response.getResults().stream()
                .map(result -> result.getOutput())
                .toList();
    }

    // Get dimensionality
    public int dimensions() {
        return embeddingModel.dimensions();
    }
}
```

### Quick Test

```java
@Bean
public CommandLineRunner testEmbeddings(EmbeddingModel embeddingModel) {
    return args -> {
        float[] v1 = embeddingModel.embed("Java is a programming language");
        float[] v2 = embeddingModel.embed("Python is a programming language");
        float[] v3 = embeddingModel.embed("The weather is nice today");

        System.out.printf("Dimensions: %d%n", embeddingModel.dimensions());
        System.out.printf("sim(java, python) = %.4f%n", cosineSimilarity(v1, v2));
        System.out.printf("sim(java, weather)= %.4f%n", cosineSimilarity(v1, v3));
    };
}

private double cosineSimilarity(float[] a, float[] b) {
    double dot = 0, normA = 0, normB = 0;
    for (int i = 0; i < a.length; i++) {
        dot  += a[i] * b[i];
        normA += a[i] * a[i];
        normB += b[i] * b[i];
    }
    return dot / (Math.sqrt(normA) * Math.sqrt(normB));
}
```

---

## 4. The VectorStore Abstraction

`VectorStore` is Spring AI's portable interface for storing and searching vectors.

### 4.1 Core Interface

```java
public interface VectorStore {

    // Add documents (text is embedded automatically)
    void add(List<Document> documents);

    // Delete by IDs
    void delete(List<String> idList);

    // Similarity search
    List<Document> similaritySearch(String query);

    // Similarity search with options
    List<Document> similaritySearch(SearchRequest request);
}
```

### 4.2 The Document Class

```java
import org.springframework.ai.document.Document;

// Create a document with metadata
Document doc = new Document("Spring AI is a framework for AI engineering in Java.",
    Map.of("source", "spring.io", "module", "intro", "author", "Broadcom"));

// The document gets an auto-generated UUID unless you set one
String id = doc.getId();
String text = doc.getText();
Map<String, Object> metadata = doc.getMetadata();
```

### 4.3 Adding Documents

```java
@Service
public class DocumentIngestionService {

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest(List<Document> documents) {
        vectorStore.add(documents);
    }
}
```

> When you call `vectorStore.add(docs)`, Spring AI automatically:
> 1. Calls the `EmbeddingModel` to embed each document's text
> 2. Stores the vector + text + metadata in the database

### 4.4 Similarity Search

```java
import org.springframework.ai.vectorstore.SearchRequest;

List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("What is Spring AI?")
        .topK(5)                          // return top 5 results
        .similarityThreshold(0.7)         // minimum similarity score
        .build()
);

for (Document doc : results) {
    System.out.printf("Score: %.4f | %s%n",
        doc.getMetadata().get("distance"), doc.getText());
}
```

---

## 5. Metadata Filtering

Spring AI provides a **SQL-like filter expression API** for filtering by metadata alongside similarity search:

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("How to configure security?")
        .topK(5)
        .filterExpression("module == 'security' AND author == 'Broadcom'")
        .build()
);
```

### Filter Operators

| Operator | Meaning | Example |
|----------|---------|---------|
| `==` | Equals | `module == 'security'` |
| `!=` | Not equals | `module != 'deprecated'` |
| `>` `>=` `<` `<=` | Comparison | `year >= 2024` |
| `AND` | Logical AND | `module == 'ai' AND lang == 'java'` |
| `OR` | Logical OR | `author == 'Bob' OR author == 'Alice'` |
| `IN` | Membership | `module IN ('ai', 'security', 'data')` |
| `NOT IN` | Exclusion | `module NOT IN ('deprecated', 'removed')` |

### Programmatic Filter Builder

```java
import org.springframework.ai.vectorstore.filter.Filter;
import static org.springframework.ai.vectorstore.filter.FilterExpressionBuilder.*;

FilterExpressionBuilder b = new FilterExpressionBuilder();

Filter.Expression filter = b.and(
    b.eq("module", "ai"),
    b.gte("year", 2024)
).build();

List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("Spring AI features")
        .topK(10)
        .filterExpression(filter)
        .build()
);
```

---

## 6. Configuring Vector Stores

### 6.1 PGvector (Default — PostgreSQL in Docker)

Add the dependency:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
```

Add to your Docker Compose:

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg17
    container_name: postgres
    environment:
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
      POSTGRES_DB: springai
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U springai"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  postgres_data:
```

`application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    vectorstore:
      pgvector:
        index-type: HNSW           # or IVFFLAT
        distance: COSINE_DISTANCE   # or EUCLIDEAN_DISTANCE, INNER_PRODUCT
        dimensions: 768            # must match your embedding model
        schema-name: public
        table-name: vector_store
        initialize-schema: true     # auto-create table
```

> **`dimensions` must match your embedding model!** Ollama `nomic-embed-text` = 768.

### 6.2 Redis

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-redis</artifactId>
</dependency>
```

`application.yml`:

```yaml
spring:
  ai:
    vectorstore:
      redis:
        index: spring-ai-index
        prefix: "spring-ai:"
        initialize-schema: true
```

### 6.3 Chroma (Alternative)

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-chroma</artifactId>
</dependency>
```

Docker Compose addition:

```yaml
services:
  chroma:
    image: chromadb/chroma:latest
    container_name: chroma
    ports:
      - "8000:8000"
    volumes:
      - chroma_data:/chroma/chroma

volumes:
  chroma_data:
```

```yaml
spring:
  ai:
    vectorstore:
      chroma:
        client:
          base-url: http://localhost:8000
        collection-name: spring-ai-collection
        initialize-schema: true
```

> A full configuration reference for all 20+ stores is in [Appendix B](appendix-b-vector-stores.md).

---

## 7. End-to-End Example: Storing and Querying Documents

```java
package edu.university.springai.vectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class KnowledgeBaseService {

    private final VectorStore vectorStore;

    public KnowledgeBaseService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingestDocument(String text, String topic, String author) {
        Document doc = new Document(text,
            Map.of("topic", topic, "author", author));
        vectorStore.add(List.of(doc));
    }

    public List<Document> search(String query, String topicFilter, int topK) {
        SearchRequest.Builder builder = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(0.6);

        if (topicFilter != null) {
            builder.filterExpression("topic == '" + topicFilter + "'");
        }

        return vectorStore.similaritySearch(builder.build());
    }
}
```

```java
@RestController
@RequestMapping("/api/kb")
public class KnowledgeBaseController {

    private final KnowledgeBaseService kbService;

    public KnowledgeBaseController(KnowledgeBaseService kbService) {
        this.kbService = kbService;
    }

    @PostMapping("/ingest")
    public String ingest(@RequestBody IngestRequest req) {
        kbService.ingestDocument(req.text(), req.topic(), req.author());
        return "Ingested successfully";
    }

    @GetMapping("/search")
    public List<String> search(@RequestParam String q,
                                @RequestParam(required = false) String topic,
                                @RequestParam(defaultValue = "5") int topK) {
        return kbService.search(q, topic, topK).stream()
                .map(Document::getText)
                .toList();
    }

    public record IngestRequest(String text, String topic, String author) {}
}
```

Test:

```bash
# Ingest
curl -X POST http://localhost:8080/api/kb/ingest \
  -H "Content-Type: application/json" \
  -d '{"text":"Spring AI provides a ChatClient fluent API","topic":"spring-ai","author":"docs"}'

curl -X POST http://localhost:8080/api/kb/ingest \
  -H "Content-Type: application/json" \
  -d '{"text":"React is a JavaScript library for building UIs","topic":"react","author":"docs"}'

# Search
curl "http://localhost:8080/api/kb/search?q=chat+API&topic=spring-ai&topK=3"
```

---

## 8. Hands-On Lab

### Lab 07.1: Document Store with PGvector

1. Start PostgreSQL with PGvector via Docker Compose
2. Configure the PGvector vector store with `nomic-embed-text` (768 dimensions)
3. Ingest 10 text snippets about different programming topics with metadata (`topic`, `language`)
4. Build search endpoints: one without filtering, one with metadata filtering by `topic`
5. Verify similarity scores for relevant vs. irrelevant queries

### Lab 07.2: Multi-Store Comparison

1. Configure both PGvector and Redis vector stores simultaneously
2. Use `@Qualifier` to inject specific store beans
3. Ingest the same documents into both
4. Compare search results and latency between stores

---

## 9. References

- Vector Databases: <https://docs.spring.io/spring-ai/reference/api/vectordbs.html>
- PGvector Store: <https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html>
- Metadata Filters: <https://docs.spring.io/spring-ai/reference/api/vectordbs.html#metadata-filters>
- Vector Embeddings Guide: <https://www.pinecone.io/learn/vector-embeddings/>
- HNSW Index: <https://github.com/pgvector/pgvector#hnsw>

---

**Next:** [Module 08 — Retrieval Augmented Generation (RAG) →](08-rag.md)