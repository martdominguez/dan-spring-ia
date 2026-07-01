# Module 06 — Structured Output

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Understand the Structured Output Converter architecture
- Use `entity(Class)` to return typed Java records
- Work with `BeanOutputConverter`, `MapOutputConverter`, and `ListOutputConverter`
- Create custom converters
- Generate and validate JSON schemas

---

## 2. The Problem

AI models return strings. Even when you ask for JSON, you get a `java.lang.String` containing JSON — not a structured data type.

```
User:    "Return the weather as JSON: {city, temp, unit}"
Model:   '{"city":"Madrid","temp":25,"unit":"C"}'

// This is a String. You must manually parse it:
ObjectMapper mapper = new ObjectMapper();
Weather w = mapper.readValue(response, Weather.class);  // manual, error-prone
```

Problems:
1. The model may not return valid JSON
2. The model may add extra text ("Here's the JSON: ...")
3. Manual parsing is boilerplate
4. No compile-time type safety

---

## 3. Spring AI's Solution: Structured Output

Spring AI provides **automatic structured output** through the `.entity()` method and a set of converters.

### 3.1 The Simplest Case: `.entity(Class)`

```java
record Weather(String city, int temperature, String unit) {}

Weather weather = chatClient.prompt()
    .user("What's the current weather in Madrid? Return city, temperature (Celsius), and unit.")
    .call()
    .entity(Weather.class);

// weather.city() == "Madrid"
// weather.temperature() == 25
// weather.unit() == "C"
```

What happens behind the scenes:
1. Spring AI generates a JSON schema from the `Weather` record
2. It appends format instructions to the prompt automatically
3. The model returns JSON
4. Spring AI parses the JSON into a `Weather` instance
5. If parsing fails, it retries (with fallback logic)

### 3.2 Architecture

```
Your Code: .entity(Weather.class)
                │
                ▼
┌──────────────────────────────┐
│  StructuredOutputConverter   │
│  ┌─────────────────────────┐ │
│  │ 1. Generate JSON Schema │ │  ← from Class/Record
│  │ 2. Append to user prompt│ │
│  │ 3. Call ChatModel       │ │
│  │ 4. Parse response JSON  │ │
│  │ 5. Convert to Java type │ │
│  └─────────────────────────┘ │
└──────────────────────────────┘
                │
                ▼
        Weather instance
```

---

## 4. Built-in Converters

### 4.1 BeanOutputConverter

Maps JSON to a Java record or POJO class. This is what `.entity(Class)` uses internally.

```java
record Author(String name, String nationality, List<String> famousWorks) {}

Author author = chatClient.prompt()
    .user("Tell me about the author Gabriel García Márquez. " +
          "Include name, nationality, and famous works.")
    .call()
    .entity(Author.class);
```

Direct usage:

```java
import org.springframework.ai.converter.BeanOutputConverter;

BeanOutputConverter<Author> converter = new BeanOutputConverter<>(Author.class);

// Get the format instructions to embed in your prompt
String formatInstructions = converter.getFormat();

String prompt = "Tell me about Gabriel García Márquez.\n\n" + formatInstructions;

String response = chatClient.prompt(prompt).call().content();

Author author = converter.convert(response);
```

### 4.2 MapOutputConverter

Maps JSON to `java.util.Map<String, Object>`:

```java
Map<String, Object> weather = chatClient.prompt()
    .user("What is the weather in Tokyo? Return as JSON with fields: city, temperature, condition.")
    .call()
    .entity(new ParameterizedTypeReference<Map<String, Object>>() {});

// weather.get("city") == "Tokyo"
// weather.get("temperature") == 18
```

### 4.3 ListOutputConverter

Maps a response to `java.util.List<String>` (one item per line):

```java
List<String> tips = chatClient.prompt()
    .user("Give me 5 tips for writing clean code. One tip per line.")
    .call()
    .entity(new ParameterizedTypeReference<List<String>>() {});

// tips == ["Use meaningful names.", "Keep methods short.", ...]
```

### 4.4 Summary Table

| Converter | Returns | Use Case |
|-----------|---------|----------|
| `BeanOutputConverter<T>` | `T` (record/POJO) | Structured domain objects |
| `MapOutputConverter` | `Map<String, Object>` | Dynamic/unknown JSON structure |
| `ListOutputConverter` | `List<String>` | Simple list of strings |

---

## 5. Nested Records and Complex Types

Spring AI handles nested records, generics, and collections:

```java
record Address(String street, String city, String zipCode) {}
record Person(String name, int age, Address address, List<String> hobbies) {}

Person person = chatClient.prompt()
    .user("Create a fictional person with an address and hobbies.")
    .call()
    .entity(Person.class);

// person.name()                 -> "Alice"
// person.age()                  -> 30
// person.address().city()      -> "Madrid"
// person.hobbies()             -> ["reading", "coding", "hiking"]
```

### Enums

```java
record Book(String title, String author, Genre genre) {}

enum Genre {
    FICTION, NON_FICTION, SCIENCE, HISTORY, TECHNICAL
}

Book book = chatClient.prompt()
    .user("Recommend a science book with title, author, and genre.")
    .call()
    .entity(Book.class);

// book.genre() == Genre.SCIENCE
```

---

## 6. Collections with ParameterizedTypeReference

For `List<T>` or `Map<K, V>`, use `ParameterizedTypeReference`:

```java
import org.springframework.core.ParameterizedTypeReference;

List<Book> books = chatClient.prompt()
    .user("Recommend 3 programming books with title, author, and genre.")
    .call()
    .entity(new ParameterizedTypeReference<List<Book>>() {});

books.forEach(b -> System.out.println(b.title() + " by " + b.author()));
```

---

## 7. Custom Converters

You can implement the `StructuredOutputConverter<T>` interface for custom logic:

```java
import org.springframework.ai.converter.StructuredOutputConverter;
import org.springframework.ai.chat.model.ChatResponse;

public class CsvOutputConverter implements StructuredOutputConverter<String> {

    @Override
    public String getFormat() {
        return "Your response must be in CSV format with a header row. " +
               "Do not use markdown code blocks. " +
               "Format: field1,field2,field3\\nvalue1,value2,value3";
    }

    @Override
    public String convert(String response) {
        // Strip markdown code fences if present
        return response.replaceAll("```csv\\s*", "")
                        .replaceAll("```\\s*", "")
                        .trim();
    }
}
```

Usage:

```java
CsvOutputConverter converter = new CsvOutputConverter();

String format = converter.getFormat();
String response = chatClient.prompt()
    .user("List 3 countries with their capitals and populations.\n\n" + format)
    .call()
    .content();

String csv = converter.convert(response);
```

---

## 8. Structured Output with Streaming

Structured output works with `.stream()` too — the converter waits until the full response is assembled:

```java
Mono<Weather> weatherMono = chatClient.prompt()
    .user("Weather in Berlin")
    .stream()
    .entity(Weather.class)
    .onComplete()
    .map(result -> result.content());
```

---

## 9. Validation and Error Handling

### 9.1 Automatic Retry

If the model returns malformed JSON, Spring AI's converter may fail. Handle this gracefully:

```java
record Product(String name, double price, String currency) {}

try {
    Product product = chatClient.prompt()
        .user("Extract product info: 'Wireless Mouse, $29.99 USD'")
        .call()
        .entity(Product.class);
    System.out.println(product);
} catch (Exception e) {
    // Fallback: manual parsing or retry with a more explicit prompt
    System.err.println("Structured output failed: " + e.getMessage());
}
```

### 9.2 Using Validation Annotations

Combine with Jakarta Validation for additional safety:

```java
import jakarta.validation.constraints.*;

record Customer(
    @NotBlank String name,
    @Email String email,
    @Min(0) @Max(150) int age
) {}

Customer customer = chatClient.prompt()
    .user("Create a fictional customer with name, email, and age.")
    .call()
    .entity(Customer.class);

// Optionally validate
Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
if (!violations.isEmpty()) {
    throw new IllegalArgumentException("Invalid customer: " + violations);
}
```

---

## 10. System Prompt + Structured Output

Combine a system persona with structured output:

```java
record CourseReview(
    String courseName,
    int rating,              // 1-5
    String summary,
    List<String> pros,
    List<String> cons,
    String recommendation    // "TAKE" or "SKIP"
) {}

CourseReview review = chatClient.prompt()
    .system("""
        You are a university course reviewer.
        Analyze the course description and provide a structured review.
        Rating must be 1-5. Recommendation must be "TAKE" or "SKIP".
        """)
    .user("""
        Course: Distributed Systems (CS-401)
        Description: Covers consensus algorithms, distributed transactions,
        CAP theorem, and eventual consistency. Heavy on theory and Java labs.
        """)
    .call()
    .entity(CourseReview.class);
```

---

## 11. Hands-On Lab

### Lab 06.1: Information Extraction API

**Objective:** Extract structured information from unstructured text.

1. Define records: `PersonInfo(String name, int age, String occupation, List<String> skills)`
2. Build an endpoint `POST /api/extract` that accepts unstructured text (e.g., a biographical paragraph)
3. Use `.entity(PersonInfo.class)` to extract structured person data
4. Return the record as JSON

### Lab 06.2: Multi-Record Extraction

**Objective:** Extract a list of structured records from a single prompt.

1. Define: `Event(String name, String date, String location, String description)`
2. Build an endpoint `POST /api/extract-events` that accepts a news article
3. Use `ParameterizedTypeReference<List<Event>>` to extract all events mentioned
4. Return the list as JSON

### Lab 06.3: Custom CSV Converter

1. Implement a `CsvOutputConverter` that produces CSV from a model response
2. Build an endpoint `POST /api/to-csv` that takes unstructured tabular text and returns CSV
3. Add validation to ensure the model produces parseable CSV

---

## 12. References

- Structured Output Documentation: <https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html>
- Jackson Annotations: <https://github.com/FasterXML/jackson-annotations>
- Jakarta Validation: <https://jakarta.ee/specifications/bean-validation/>

---

**Next:** [Module 07 — Embeddings and Vector Databases →](07-embeddings-vector-databases.md)