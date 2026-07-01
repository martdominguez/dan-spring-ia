# Module 08 — Retrieval Augmented Generation (RAG)

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand the RAG pattern and its two phases (batch ETL + retrieval)
- Build an ETL pipeline: Extract, Transform, Load
- Apply document splitting strategies
- Use the `QuestionAnswerAdvisor` and `RetrievalAugmentationAdvisor`
- Build a "Chat with your documentation" application

---

## 2. The RAG Pattern

**Retrieval Augmented Generation (RAG)** overcomes the fundamental limitation of LLMs: they don't know your private data. RAG retrieves relevant documents from a vector store and injects them into the prompt, so the model answers grounded in your data.

### 2.1 Two-phase Architecture

```
═══════════════════════════════════════════════════════════════════
PHASE 1: BATCH — Ingest documents into the vector store
═══════════════════════════════════════════════════════════════════

  PDF / HTML / TXT / JSON
         │
         ▼
  ┌─────────────┐
  │  EXTRACT     │  DocumentReader reads raw documents
  └──────┬──────┘
         ▼
  ┌─────────────┐
  │  TRANSFORM   │  DocumentTransformer splits into chunks
  │  (Split)    │  preserving semantic boundaries
  └──────┬──────┘
         ▼
  ┌─────────────┐
  │  LOAD        │  DocumentWriter embeds and stores
  │  (Embed +   │  chunks in the VectorStore
  │   Store)   │
  └─────────────┘

═══════════════════════════════════════════════════════════════════
PHASE 2: REQUEST — Answer user questions using retrieved context
═══════════════════════════════════════════════════════════════════

  User: "What is our vacation policy?"
         │
         ▼
  ┌──────────────────┐
  │ Embed the question│ →  Vector
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │ Vector similarity │ →  Top-K relevant chunks
  │ search in store   │
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │ Build augmented   │ →  Question + retrieved context → prompt
  │ prompt            │
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │ Call ChatModel    │ →  Grounded answer
  └──────────────────┘
```

---

## 3. The ETL Pipeline

Spring AI provides an ETL framework with three interfaces:

| Interface | Role | Example Implementations |
|-----------|------|-------------------------|
| `DocumentReader` | Extract | `PagePdfDocumentReader`, `TikaDocumentReader`, `JsonReader`, `TextReader` |
| `DocumentTransformer` | Transform | `TokenTextSplitter`, `ContentFormatTransformer`, `KeywordMetadataEnricher` |
| `DocumentWriter` | Load | `VectorStore` (implements `DocumentWriter`), via `VectorStoreWriter` |

### 3.1 Extract (DocumentReader)

```java
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

// Text file
Resource textResource = new ClassPathResource("docs/course-syllabus.txt");
TextReader textReader = new TextReader(textResource);
List<Document> textDocs = textReader.get();

// PDF file (per-page)
Resource pdfResource = new ClassPathResource("docs/student-handbook.pdf");
PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(pdfResource);
List<Document> pdfDocs = pdfReader.get();

// Any format (Word, HTML, etc.) via Apache Tika
Resource tikaResource = new ClassPathResource("docs/presentation.pptx");
TikaDocumentReader tikaReader = new TikaDocumentReader(tikaResource);
List<Document> tikaDocs = tikaReader.get();
```

### 3.2 Transform (DocumentSplitter)

The most important transformation is **splitting** large documents into chunks that fit within the model's context window.

```java
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

// Token-based splitting (recommended)
TokenTextSplitter splitter = new TokenTextSplitter(
    1000,   // defaultChunkSize — tokens per chunk
    350,    // minChunkSizeChars
    10,     // minChunkLengthToEmbed
    10000,  // maxNumChunks
    true    // keepSeparator
);

List<Document> chunks = splitter.apply(pdfDocs);
```

### 3.3 Why Splitting Matters

| Without Splitting | With Splitting |
|--------------------|----------------|
| Document exceeds context window | Each chunk fits comfortably |
| Model processes only the beginning | All chunks are searchable |
| Poor retrieval granularity | Precise retrieval of relevant sections |

**Best practices:**
- Split at **semantic boundaries** (paragraph breaks, headings, section ends)
- Avoid splitting in the middle of a sentence, paragraph, or code block
- Chunk size: ~1,000 tokens (a small percentage of a typical 8K–32K context window)
- Overlap: include some overlap (e.g., 100–200 tokens) to preserve context between chunks

### 3.4 Load (VectorStore)

```java
import org.springframework.ai.vectorstore.VectorStore;

// The VectorStore implements DocumentWriter
vectorStore.add(chunks);  // automatically embeds and stores
```

### 3.5 Full ETL Pipeline

```java
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.core.io.ClassPathResource;

@Service
public class EtlPipelineService {

    private final VectorStore vectorStore;

    public EtlPipelineService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingestTextDocument(String resourcePath) {
        // 1. EXTRACT
        var reader = new TextReader(new ClassPathResource(resourcePath));
        List<Document> rawDocs = reader.get();

        // 2. TRANSFORM (split)
        var splitter = new TokenTextSplitter(1000, 350, 10, 10000, true);
        List<Document> chunks = splitter.apply(rawDocs);

        // 3. LOAD (embed + store)
        vectorStore.add(chunks);

        return chunks.size();
    }

    public int ingestPdf(String resourcePath) {
        var reader = new PagePdfDocumentReader(new ClassPathResource(resourcePath));
        List<Document> rawDocs = reader.get();

        var splitter = new TokenTextSplitter(1000, 350, 10, 10000, true);
        List<Document> chunks = splitter.apply(rawDocs);

        vectorStore.add(chunks);
        return chunks.size();
    }
}
```

---

## 4. The QuestionAnswerAdvisor

The `QuestionAnswerAdvisor` is a built-in advisor that automates RAG retrieval for each user question. It:

1. Embeds the user's question
2. Searches the vector store for relevant documents
3. Injects the retrieved context into the prompt
4. Sends the augmented prompt to the model

### 4.1 Basic Usage

```java
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;

@Bean
public ChatClient ragChatClient(ChatClient.Builder builder, VectorStore vectorStore) {
    return builder
            .defaultSystem("Answer questions based only on the provided context. " +
                    "If the context doesn't contain the answer, say 'I don't have enough information.'")
            .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
            .build();
}
```

Now every prompt automatically gets RAG:

```java
String answer = ragClient.prompt()
    .user("What is the grading policy?")
    .call()
    .content();
```

### 4.2 Custom Search Configuration

```java
@Bean
public ChatClient ragChatClient(ChatClient.Builder builder, VectorStore vectorStore) {
    SearchRequest searchRequest = SearchRequest.builder()
            .topK(5)
            .similarityThreshold(0.7)
            .build();

    return builder
            .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore, searchRequest))
            .build();
}
```

### 4.3 Custom Prompt Template

By default, the advisor uses a built-in template. You can customize it:

```java
String customTemplate = """
    Context information is below, enclosed in <context> tags.
    <context>
    {question_answer_context}
    </context>

    Given the context and provided history information and not prior knowledge,
    reply to the user comment. If the answer is not in the context, inform
    the user that you don't know.

    User comment: {question_answer_question}
    """;

@Bean
public ChatClient ragChatClient(ChatClient.Builder builder, VectorStore vectorStore) {
    return builder
            .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore,
                SearchRequest.builder().topK(5).build(),
                customTemplate))
            .build();
}
```

---

## 5. The RetrievalAugmentationAdvisor

For more advanced RAG workflows, Spring AI 2.0 provides the `RetrievalAugmentationAdvisor` which separates retrieval and augmentation into configurable steps:

```java
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;

@Bean
public ChatClient advancedRagClient(ChatClient.Builder builder, VectorStore vectorStore) {
    // Multi-query expansion: generate multiple variations of the query
    MultiQueryExpander expander = MultiQueryExpander.builder()
            .chatClientBuilder(builder)
            .numberOfQueries(3)
            .build();

    RetrievalAugmentationAdvisor advisor = RetrievalAugmentationAdvisor.builder()
            .queryExpander(expander)
            .documentRetriever(VectorStoreDocumentRetriever.builder()
                    .vectorStore(vectorStore)
                    .topK(5)
                    .similarityThreshold(0.7)
                    .build())
            .build();

    return builder.defaultAdvisors(advisor).build();
}
```

---

## 6. Building a "Chat with Your Documentation" App

### 6.1 Project Setup

Dependencies:
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
```

### 6.2 Docker Compose

```yaml
services:
  ollama:
    image: ollama/ollama:latest
    ports: ["11434:11434"]
    volumes: ["ollama_data:/root/.ollama"]

  postgres:
    image: pgvector/pgvector:pg17
    environment:
      POSTGRES_USER: springai
      POSTGRES_PASSWORD: springai
      POSTGRES_DB: springai
    ports: ["5432:5432"]
    volumes: ["postgres_data:/var/lib/postgresql/data"]
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U springai"]
      interval: 10s
      retries: 5

volumes:
  ollama_data:
  postgres_data:
```

### 6.3 Application Configuration

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/springai
    username: springai
    password: springai
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: llama3.2
      embedding:
        model: nomic-embed-text
    vectorstore:
      pgvector:
        index-type: HNSW
        distance: COSINE_DISTANCE
        dimensions: 768
        initialize-schema: true
```

### 6.4 Full Implementation

```java
// ─── ETL / Ingestion Service ───
@Service
public class DocIngestionService {

    private final VectorStore vectorStore;

    public DocIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingestText(String text, String source) {
        Document doc = new Document(text, Map.of("source", source));
        TokenTextSplitter splitter = new TokenTextSplitter(800, 300, 10, 10000, true);
        List<Document> chunks = splitter.apply(List.of(doc));
        vectorStore.add(chunks);
        return chunks.size();
    }
}

// ─── RAG Chat Service ───
@Service
public class RagChatService {

    private final ChatClient ragChatClient;

    public RagChatService(ChatClient ragChatClient) {
        this.ragChatClient = ragChatClient;
    }

    public String ask(String question) {
        return ragChatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}

// ─── ChatClient Configuration ───
@Configuration
public class RagConfig {

    @Bean
    public ChatClient ragChatClient(ChatClient.Builder builder, VectorStore vectorStore) {
        return builder
                .defaultSystem("You are a documentation assistant. " +
                        "Answer based only on the retrieved context. " +
                        "If the context doesn't contain the answer, say so.")
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(SearchRequest.builder()
                                .topK(5)
                                .similarityThreshold(0.7)
                                .build())
                        .build())
                .build();
    }
}

// ─── REST Controller ───
@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final DocIngestionService ingestionService;
    private final RagChatService chatService;

    public RagController(DocIngestionService ingestionService, RagChatService chatService) {
        this.ingestionService = ingestionService;
        this.chatService = chatService;
    }

    @PostMapping("/ingest")
    public Map<String, Object> ingest(@RequestBody IngestRequest req) {
        int chunks = ingestionService.ingestText(req.text(), req.source());
        return Map.of("status", "ok", "chunksCreated", chunks);
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody QaRequest req) {
        String answer = chatService.ask(req.question());
        return Map.of("answer", answer);
    }

    public record IngestRequest(String text, String source) {}
    public record QaRequest(String question) {}
}
```

### 6.5 Test the Application

```bash
# 1. Start services
docker compose up -d
docker exec -it ollama ollama pull llama3.2
docker exec -it ollama ollama pull nomic-embed-text

# 2. Ingest documents
curl -X POST http://localhost:8080/api/rag/ingest \
  -H "Content-Type: application/json" \
  -d '{"text": "The university grading policy uses a 0-100 scale... A passing grade is 60 or above.", "source": "handbook"}'

curl -X POST http://localhost:8080/api/rag/ingest \
  -H "Content-Type: application/json" \
  -d '{"text": "Vacation policy: students are entitled to 30 days of vacation per academic year.", "source": "policies"}'

# 3. Ask questions
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How many vacation days do students get?"}'

# Expected: "Students are entitled to 30 days of vacation per academic year."
```

---

## 7. RAG Best Practices

| Practice | Recommendation |
|----------|----------------|
| Chunk size | 500–1,000 tokens (keep below 10% of context window) |
| Overlap | 100–200 tokens between chunks |
| Top-K | Start with 3–5, tune based on context window and precision needs |
| Similarity threshold | 0.6–0.8; lower = more results (noisier), higher = fewer (more precise) |
| System prompt | Instruct the model to answer only from context |
| Metadata | Tag documents with source, author, date, topic for filtering |
| Pre-processing | Clean text, remove headers/footers from PDFs, normalize whitespace |
| Evaluation | Use the Evaluator API (Module 15) to measure answer relevance |

---

## 8. Hands-On Lab

### Lab 08.1: PDF Ingestion and Chat

**Objective:** Build a complete RAG app over a PDF document.

1. Place a PDF (e.g., a research paper or the university handbook) in `src/main/resources/docs/`
2. Implement an `ApplicationRunner` that ingests the PDF on startup using `PagePdfDocumentReader` + `TokenTextSplitter`
3. Configure a `QuestionAnswerAdvisor` with `topK=5` and `similarityThreshold=0.7`
4. Build a `POST /api/rag/ask` endpoint and test it with 10 questions about the PDF content
5. For each question, also return the retrieved document snippets (from advisor context)

### Lab 08.2: Multi-Source RAG with Metadata Filtering

1. Ingest documents from at least 3 different sources with metadata: `{ "source": "handbook" | "policies" | "faq" }`
2. Build an endpoint that accepts a question + optional source filter
3. Use the filter expression to restrict retrieval to a specific source
4. Compare answers with and without filtering

---

## 9. References

- RAG Documentation: <https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html>
- ETL Pipeline: <https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html>
- ChatClient RAG: <https://docs.spring.io/spring-ai/reference/api/chatclient.html#_retrieval_augmented_generation>
- RAG Survey (Gao et al., 2023): <https://arxiv.org/abs/2312.10997>
- PGvector Indexing: <https://github.com/pgvector/pgvector#hnsw>

---

**Next:** [Module 09 — Tool Calling (Function Calling) →](09-tool-calling.md)