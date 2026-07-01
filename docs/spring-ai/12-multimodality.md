# Module 12 — Multimodality

> **Spring AI 2.0.0** · Java 21 · Docker

---

## 1. Learning Objectives

- Send multimodal inputs (text + image + audio) to models
- Use `Media` objects with `UserMessage`
- Perform vision-based question answering
- Transcribe audio (speech-to-text)
- Generate speech (text-to-speech) and images

---

## 2. What Is Multimodality?

**Multimodality** refers to models that can process multiple input types — text, images, and audio — within a single interaction. Spring AI supports:

| Capability | Direction | Spring AI API |
|------------|-----------|---------------|
| Vision (image understanding) | Image + Text → Text | `Media` in `UserMessage` |
| Audio Transcription | Audio → Text | `AudioTranscriptionModel` |
| Text-to-Speech (TTS) | Text → Audio | `SpeechModel` |
| Image Generation | Text → Image | `ImageModel` |

---

## 3. Vision: Image + Text → Text

### 3.1 Supported Models

| Provider | Model | Vision Support |
|----------|-------|----------------|
| OpenAI | GPT-4o, GPT-4 Vision | ✅ |
| Anthropic | Claude 3.5 Sonnet | ✅ |
| Ollama | LLaVA | ✅ |
| Google | Gemini 1.5 Pro | ✅ |

### 3.2 Using Ollama with LLaVA (Local, Docker)

Pull the model:

```bash
docker exec -it ollama ollama pull llava
```

Add to `application.yml`:

```yaml
spring:
  ai:
    ollama:
      chat:
        model: llava   # or configure per-request
```

### 3.3 The Media Class

`Media` wraps binary content with a content type (MIME type):

```java
import org.springframework.ai.chat.messages.Media;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.util.MimeTypeUtils;

// From a classpath resource
var imageResource = new ClassPathResource("images/diagram.png");
Media imageMedia = new Media(MimeTypeUtils.IMAGE_PNG, imageResource);

// From a URL
Media urlMedia = new Media(MimeTypeUtils.IMAGE_PNG,
    new URL("https://example.com/photo.jpg"));

// From raw bytes
byte[] imageBytes = Files.readAllBytes(Path.of("photo.jpg"));
Media bytesMedia = new Media(MimeTypeUtils.IMAGE_JPEG, imageBytes);
```

### 3.4 Vision Question Answering

```java
import org.springframework.ai.chat.messages.Media;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.util.MimeTypeUtils;

@Service
public class VisionService {

    private final ChatClient chatClient;

    public VisionService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String askAboutImage(String question, String imagePath) {
        var imageResource = new ClassPathResource(imagePath);
        Media imageMedia = new Media(MimeTypeUtils.IMAGE_PNG, imageResource);

        UserMessage userMessage = new UserMessage(question, imageMedia);

        return chatClient.prompt()
                .messages(userMessage)
                .call()
                .content();
    }
}
```

### 3.5 REST Endpoint for Image Upload

```java
@RestController
@RequestMapping("/api/vision")
public class VisionController {

    private final VisionService visionService;

    public VisionController(VisionService visionService) {
        this.visionService = visionService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String analyzeImage(@RequestParam("file") MultipartFile file,
                               @RequestParam(defaultValue = "Describe this image") String question) throws IOException {
        // Save to temp and pass as resource, or convert directly
        Media media = new Media(MimeTypeUtils.IMAGE_JPEG, file.getBytes());

        UserMessage message = new UserMessage(question, media);

        return chatClient.prompt()
                .messages(message)
                .call()
                .content();
    }
}
```

Test:

```bash
curl -X POST http://localhost:8080/api/vision/analyze \
  -F "file=@screenshot.png" \
  -F "question=What architecture pattern is shown in this diagram?"
```

---

## 4. Audio Transcription (Speech-to-Text)

### 4.1 Spring AI API

```java
import org.springframework.ai.audio.transcription.AudioTranscriptionModel;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;

@Service
public class TranscriptionService {

    private final AudioTranscriptionModel transcriptionModel;

    public TranscriptionService(AudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribe(String audioPath) throws IOException {
        var audioResource = new ClassPathResource(audioPath);
        var media = new Media(MimeTypeUtils.AUDIO_MPEG, audioResource);

        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(media);
        AudioTranscriptionResponse response = transcriptionModel.call(prompt);

        return response.getResult().getOutput();
    }
}
```

### 4.2 OpenAI Whisper Configuration

```yaml
spring:
  ai:
    openai:
      audio:
        transcription:
          model: whisper-1
```

> Ollama does not currently support audio transcription — use OpenAI Whisper for this capability.

---

## 5. Text-to-Speech (TTS)

### 5.1 Spring AI API

```java
import org.springframework.ai.audio.speech.SpeechModel;
import org.springframework.ai.audio.speech.SpeechPrompt;
import org.springframework.ai.audio.speech.SpeechResponse;

@Service
public class TtsService {

    private final SpeechModel speechModel;

    public TtsService(SpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    public byte[] speak(String text) {
        SpeechPrompt prompt = new SpeechPrompt(text);
        SpeechResponse response = speechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

### 5.2 REST Endpoint

```java
@RestController
@RequestMapping("/api/tts")
public class TtsController {

    private final TtsService ttsService;

    public TtsController(TtsService ttsService) {
        this.ttsService = ttsService;
    }

    @PostMapping(value = "/speak", produces = MediaType AUDIO_MPEG_VALUE)
    public byte[] speak(@RequestBody SpeakRequest request) {
        return ttsService.speak(request.text());
    }

    public record SpeakRequest(String text) {}
}
```

```bash
curl -X POST http://localhost:8080/api/tts/speak \
  -H "Content-Type: application/json" \
  -d '{"text": "Hello, welcome to the Spring AI course"}' \
  --output speech.mp3
```

---

## 6. Image Generation

### 6.1 Spring AI API

```java
import org.springframework.ai.image.ImageClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;

@Service
public class ImageGenService {

    private final ImageModel imageModel;

    public ImageGenService(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    public String generateImage(String prompt) {
        ImageOptions options = OpenAiImageOptions.builder()
                .model("dall-e-3")
                .height(1024)
                .width(1024)
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(prompt, options);
        ImageResponse response = imageModel.call(imagePrompt);

        return response.getResult().getOutput().getUrl();
    }
}
```

> Image generation requires OpenAI's DALL·E or Stability AI — no local Ollama alternative exists for image generation in this course.

---

## 7. Multimodality Comparison Table

| Capability | Ollama (Local) | OpenAI | Anthropic |
|------------|----------------|--------|-----------|
| Vision | `llava` | GPT-4o | Claude 3.5 |
| Audio transcription | ❌ | Whisper | ❌ |
| TTS | ❌ | TTS-1 | ❌ |
| Image generation | ❌ | DALL·E 3 | ❌ |

---

## 8. Hands-On Lab

### Lab 12.1: Vision-Based Q&A

1. Pull the `llava` model: `docker exec -it ollama ollama pull llava`
2. Place 3 images in `src/main/resources/images/`:
   - A code snippet screenshot (UML diagram, architecture diagram, or flowchart)
   - A photo of a whiteboard with text
   - A chart or graph
3. Build `POST /api/vision/analyze` that accepts an image + question
4. Test it with 3 different questions per image (e.g., "Describe what you see", "Extract the text", "What pattern does this diagram show?")

### Lab 12.2: Combined Multimodal Chat

1. Build a chat endpoint that accepts both text and optional images in the same request
2. The model should process the image and answer text questions about it
3. Combined with chat memory (Module 11), the model should remember the image context in follow-up questions

---

## 9. References

- Multimodality: <https://docs.spring.io/spring-ai/reference/api/multimodality.html>
- Image Models: <https://docs.spring.io/spring-ai/reference/api/imageclient.html>
- Audio Transcription: <https://docs.spring.io/spring-ai/reference/api/audio/transcriptions.html>
- TTS: <https://docs.spring.io/spring-ai/reference/api/audio/speech.html>
- LLaVA Model: <https://ollama.com/library/llava>

---

**Next:** [Module 13 — Model Context Protocol (MCP) →](13-mcp.md)