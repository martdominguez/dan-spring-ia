# Module 02 — Core AI Concepts in Spring AI

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Overview

This module introduces the fundamental AI concepts that Spring AI builds upon. You need a solid grasp of these concepts before writing any code — they determine how you design prompts, structure outputs, and choose between techniques like RAG and tool calling.

---

## 2. AI Models

An **AI model** is an algorithm trained on large datasets to process inputs and generate outputs. Different models accept different input/output types:

| Input | Output | Model Type | Spring AI Support |
|-------|--------|------------|--------------------|
| Text | Text | Chat / LLM | ✅ |
| Text | Numbers | Embedding | ✅ |
| Text | Image | Image Generation | ✅ |
| Image + Text | Text | Vision (Multimodal) | ✅ |
| Audio | Text | Transcription | ✅ |
| Text | Audio | Text-to-Speech (TTS) | ✅ |
| Text | Flag | Moderation | ✅ |

### Pre-trained vs. Fine-tuned

Modern LLMs like GPT-4 are **pre-trained** — the "P" in GPT stands for "Pre-trained." This means the model has already learned from vast corpora and can be used immediately for general-purpose tasks without additional training. This is transformative for developers: **you do not need a machine learning background** to use these models effectively.

---

## 3. Prompts

A **prompt** is the language-based input that guides the AI model to produce a specific output. While a prompt may seem like simple text typed into a chat box, it is structurally richer.

### 3.1 Roles

Most modern chat models organize a prompt into **messages**, each with a role:

| Role | Purpose | Example |
|------|---------|---------|
| **System** | Sets behavior, context, persona | "You are a helpful university tutor." |
| **User** | The user's input / question | "Explain gradient descent." |
| **Assistant** | The model's previous responses | "Gradient descent is an optimization..." |

### 3.2 Prompt Templates

Crafting effective prompts requires context and variable substitution. Spring AI uses the [StringTemplate](https://www.stringtemplate.org/) library for prompt templates.

A prompt template in Spring AI is analogous to a **View** in Spring MVC:

```
Spring MVC:    Model (Map)  →  View Template  →  Rendered HTML
Spring AI:    Model (Map)  →  Prompt Template →  Rendered Prompt → AI Model
```

Example template:

```
Tell me a {adjective} joke about {content}.
```

With variables `adjective = "funny"` and `content = "programming"`, the rendered prompt becomes:

```
Tell me a funny joke about programming.
```

### 3.3 Prompt Engineering

**Prompt engineering** is the discipline of crafting prompts that elicit high-quality responses. It is both an art and a science. Research has shown that even counter-intuitive phrases can improve outputs — e.g., *"Take a deep breath and work on this step by step"* (Kojima et al., 2022) significantly improves chain-of-thought reasoning.

> We cover prompt engineering patterns in depth in [Module 05](05-prompts-prompt-engineering.md).

---

## 4. Tokens

**Tokens** are the atomic units that AI models process. On input, models convert words to tokens. On output, they convert tokens back to words.

### 4.1 Token Economics

**Tokens = Money.** Hosted AI models charge per token. Both input and output tokens contribute to cost.

```
1 English token ≈ 0.75 words
Shakespeare's complete works ≈ 900,000 words ≈ 1.2 million tokens
```

### 4.2 The Context Window

Every model has a **context window** — the maximum number of tokens it can process in a single API call. Text beyond this limit is not processed.

| Model | Context Window |
|-------|---------------|
| GPT-3.5 | 4K tokens |
| GPT-4 (8K) | 8,192 tokens |
| GPT-4 (32K) | 32,768 tokens |
| Claude 3.5 Sonnet | 200K tokens |
| Llama 3.1 | 128K tokens |
| Gemini 1.5 Pro | 1M+ tokens |

### Implication for Developers

If you need to summarize a 900,000-word book with GPT-4 (8K), you must engineer software that chunks the data and presents each chunk within the model's context window. **Spring AI provides the ETL pipeline to handle this** — see [Module 08](08-rag.md).

---

## 5. Embeddings

**Embeddings** are numerical representations of text, images, or audio that capture semantic meaning. They convert content into arrays of floating-point numbers called **vectors**.

```
"The cat sat on the mat."  →  [0.21, -0.34, 0.87, 0.12, ..., -0.05]  (dimension: 1536)
"The dog sat on the rug."  →  [0.19, -0.31, 0.85, 0.11, ..., -0.03]
```

### 5.1 Similarity

The **distance** between two vectors reflects the **semantic similarity** of the original texts. Closer vectors → more similar meaning.

```
distance("cat sat on mat", "dog sat on rug")   →  small  (similar)
distance("cat sat on mat", "stock market news") →  large  (dissimilar)
```

### 5.2 Dimensionality

The length of the embedding array is called the **dimensionality**. Common values:

| Provider | Model | Dimensions |
|----------|-------|------------|
| OpenAI | text-embedding-3-small | 1536 |
| OpenAI | text-embedding-3-large | 3072 |
| Ollama | nomic-embed-text | 768 |
| Cohere | embed-english-v3.0 | 1024 |

### 5.3 Semantic Space

Embeddings map content into a high-dimensional **semantic space**. Just as points on a 2D plane can be close or far, sentences about similar topics are positioned closer in this space.

This enables:
- **Semantic search** — find documents by meaning, not just keywords
- **Clustering** — group related content
- **Recommendation** — suggest similar items
- **RAG** — retrieve relevant context for the AI model

> We explore embeddings programmatically in [Module 07](07-embeddings-vector-databases.md).

---

## 6. Structured Output

AI models traditionally return a `java.lang.String`. Even when you ask for JSON, the model returns a string containing JSON — not a structured data type.

```
User:    "Return the weather as JSON: {city, temp, unit}"
Model:   '{"city":"Madrid","temp":25,"unit":"C"}'  ← This is a String, not a JSON object
```

### The Challenge

This leads to a multi-step problem:
1. Craft a prompt that reliably produces the desired format
2. Parse the string response into a usable Java data structure
3. Handle malformed or unexpected output

### Spring AI's Solution

Spring AI provides **Structured Output Converters** that:
1. Automatically append format instructions to the prompt
2. Parse the model's response
3. Map it to your Java type (records, POJOs, `Map`, `List`)

```java
record Weather(String city, int temperature, String unit) {}

Weather weather = chatClient.prompt()
    .user("What's the weather in Madrid?")
    .call()
    .entity(Weather.class);
// weather.city() == "Madrid", weather.temperature() == 25, weather.unit() == "C"
```

> Full coverage in [Module 06](06-structured-output.md).

---

## 7. Bringing Your Data to the AI Model

LLMs are frozen after training — they have no knowledge of your private data or events after their training cutoff. Three techniques address this:

### 7.1 Fine-tuning

| Aspect | Details |
|--------|---------|
| **What** | Retrain the model's internal weights on your data |
| **Pros** | Deep integration, no per-request data overhead |
| **Cons** | Expensive, requires ML expertise, slow iteration, not all models support it |
| **When** | You have a large, stable dataset and need specialized domain behavior |

### 7.2 Prompt Stuffing (RAG)

| Aspect | Details |
|--------|---------|
| **What** | Embed your data within the prompt sent to the model |
| **Pros** | No model retraining, real-time updates, works with any model |
| **Cons** | Limited by context window, per-request token cost |
| **When** | You have a large document corpus that changes frequently |

This is the approach Spring AI primarily supports via **Retrieval Augmented Generation (RAG)**.

### 7.3 Tool Calling

| Aspect | Details |
|--------|---------|
| **What** | Register Java methods as "tools" the model can invoke to fetch real-time data or take actions |
| **Pros** | Real-time data access, action execution, no context window bloat |
| **Cons** | Adds latency (external API calls), requires tool orchestration |
| **When** | You need live data (weather, stock prices, DB queries) or to perform actions |

```
┌──────────┐     1. "What's the weather in Madrid?"     ┌──────────┐
│   User   │ ──────────────────────────────────────────→ │   ChatClient │
└──────────┘                                            └──────┬──────┘
                                                               │
                                          2. Model decides to call tool
                                                               ▼
                                                        ┌──────────────┐
                                                        │  WeatherTool  │
                                                        │  (Java method)│
                                                        └──────┬──────┘
                                                               │
                                          3. Tool returns result
                                                               ▼
                                                        ┌──────────────┐
                                                        │   ChatClient   │
                                                        └──────┬──────┘
                                                               │
                                          4. Model generates final answer
                                                               ▼
                                          "It's 25°C and sunny in Madrid."
```

> Full coverage in [Module 09](09-tool-calling.md).

---

## 8. Retrieval Augmented Generation (RAG)

**RAG** is the most practical technique for incorporating your data into AI interactions. It combines prompt stuffing with vector database retrieval.

### 8.1 The Batch Phase (ETL Pipeline)

```
Documents (PDF, HTML, TXT)
        │
        ▼
┌───────────────┐
│   EXTRACT      │  DocumentReader: read raw documents
│   (Read)      │  (PDF, JSON, text, web pages)
└───────┬───────┘
        ▼
┌───────────────┐
│   TRANSFORM    │  DocumentTransformer: split into chunks
│  (Split)      │  preserving semantic boundaries
└───────┬───────┘
        ▼
┌───────────────┐
│    LOAD        │  DocumentWriter: embed each chunk
│  (Embed +     │  and store vectors in the vector DB
│   Store)     │
└───────────────┘
```

### 8.2 The Request Phase (Retrieval + Generation)

```
User Question: "What is our company's vacation policy?"
        │
        ▼
┌────────────────────┐
│  Embed the question │  Convert to vector using EmbeddingModel
└────────┬───────────┘
         ▼
┌────────────────────┐
│  Vector search      │  Find the most similar document chunks
│  (Vector Store)    │  in the vector database
└────────┬───────────┘
         ▼
┌────────────────────┐
│  Construct prompt   │  Question + retrieved chunks → prompt
└────────┬───────────┘
         ▼
┌────────────────────┐
│  Call AI Model      │  Model generates answer grounded in your data
└────────────────────┘
```

### 8.3 Document Splitting Strategy

Splitting must balance two concerns:

1. **Preserve semantic boundaries** — don't split in the middle of a paragraph, table, or code method.
2. **Keep chunk size small** — each chunk should be a small percentage of the model's token limit (e.g., 1,000 tokens for an 8K context window).

> Full implementation in [Module 08](08-rag.md).

---

## 9. Evaluating AI Responses

AI models can hallucinate — produce confident but factually incorrect output. **Evaluation** is essential.

### Approaches

| Approach | Description |
|----------|-------------|
| **Relevance checking** | Does the response actually answer the user's question? |
| **Fact-checking** | Is the response consistent with the retrieved documents in the vector store? |
| **LLM-as-a-Judge** | Use another LLM to evaluate the quality of responses |
| **Human evaluation** | Manual review for subjective quality |

Spring AI provides an `Evaluator` API for automated evaluation:

> Full coverage in [Module 15](15-evaluation-testing.md).

---

## 10. Concept Map

```
                    ┌─────────────────────────────────────────────────┐
                    │              CORE AI CONCEPTS                      │
                    │                                                   │
                    │  ┌──────────┐    ┌──────────┐    ┌──────────┐   │
                    │  │  Models   │    │  Prompts  │    │  Tokens   │   │
                    │  │ (Chat,    │    │ (System,  │    │ (Context  │   │
                    │  │  Embed,   │    │  User,    │    │  Window,  │   │
                    │  │  Image…)  │    │  Asst.)   │    │  Cost)     │   │
                    │  └──────────┘    └──────────┘    └──────────┘   │
                    │                                                   │
                    │  ┌──────────────────────────────────────────┐   │
                    │  │           STRUCTURED OUTPUT               │   │
                    │  │    (String → POJO / Record / Map)        │   │
                    │  └──────────────────────────────────────────┘   │
                    │                                                   │
                    │  ┌──────────┐    ┌──────────┐    ┌──────────┐   │
                    │  │Embeddings│    │ Vector DB │    │   RAG    │   │
                    │  │(Semantic │────│(Similarity│────│(ETL +    │   │
                    │  │ Vectors) │    │  Search) │    │ Retrieval)│   │
                    │  └──────────┘    └──────────┘    └──────────┘   │
                    │                                                   │
                    │  ┌──────────┐    ┌──────────┐                    │
                    │  │  Tool    │    │Evaluation│                    │
                    │  │ Calling  │    │ (Guard  │                    │
                    │  │ (Actions)│    │  Rails) │                    │
                    │  └──────────┘    └──────────┘                    │
                    └─────────────────────────────────────────────────┘
```

---

## 11. Summary

| Concept | One-liner |
|---------|-----------|
| **Model** | Algorithm that processes inputs and generates outputs (text, image, audio) |
| **Prompt** | Structured input with messages and roles (system, user, assistant) |
| **Prompt Template** | Parameterized prompt with variable substitution (like Spring MVC views) |
| **Token** | Atomic unit of model processing; determines cost and context limits |
| **Context Window** | Maximum tokens per API call; drives chunking strategy |
| **Embedding** | Numerical vector representation capturing semantic meaning |
| **Vector Store** | Database optimized for similarity search over embeddings |
| **Structured Output** | Mapping model's string response to typed Java objects |
| **RAG** | Prompt stuffing with relevant data retrieved from a vector store |
| **Tool Calling** | Letting the model invoke Java methods to access real-time data or take actions |
| **Evaluation** | Automated and manual quality assurance of AI responses |

---

## 12. Discussion Questions

1. If you have a 50-page company handbook and a model with an 8K context window, which technique (fine-tuning, RAG, or tool calling) would you use to let the model answer questions about it? Why?
2. Why are embeddings more useful than keyword search for "chat with your documents" applications?
3. What are the trade-offs between using a large context window (e.g., 200K tokens) and chunking with RAG?
4. How does structured output make AI integration safer in enterprise contexts?

---

## 13. References

- Spring AI Concepts: <https://docs.spring.io/spring-ai/reference/concepts.html>
- Tokenization (OpenAI): <https://platform.openai.com/tokenizer>
- Vector Embeddings Explained: <https://www.pinecone.io/learn/vector-embeddings/>
- RAG Survey (Gao et al., 2023): <https://arxiv.org/abs/2312.10997>
- StringTemplate: <https://www.stringtemplate.org/>

---

**Next:** [Module 03 — Getting Started: Your First Spring AI Application →](03-getting-started.md)