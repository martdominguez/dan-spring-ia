# Módulo 12 — Multimodalidad

> Texto · imagen · audio · TTS · generación de imágenes

## 1. Qué es multimodalidad

Una aplicación multimodal trabaja con más de un tipo de dato: texto, imagen, audio o video. Spring AI ofrece abstracciones para enviar medios a modelos y procesar respuestas.

## 2. Objetos `Media`

```java
Media image = new Media(
    MimeTypeUtils.IMAGE_PNG,
    new ClassPathResource("diagram.png")
);
```

Puede combinarse texto e imagen:

```java
String answer = chatClient.prompt()
    .user(u -> u
        .text("Describe the architecture shown in this diagram.")
        .media(image))
    .call()
    .content();
```

## 3. Visión

Casos de uso:

- Describir diagramas.
- Extraer texto visible.
- Revisar capturas de pantalla.
- Detectar elementos en una imagen.
- Explicar arquitectura visual.

Buenas prácticas:

- Enviar imágenes legibles y con resolución suficiente.
- Evitar recortes ambiguos.
- Pedir formato estructurado si se necesita procesamiento posterior.

## 4. Transcripción de audio

```java
AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(
    new ClassPathResource("meeting.wav")
);

AudioTranscriptionResponse response = transcriptionModel.call(prompt);
String text = response.getResult().getOutput();
```

Casos típicos:

- Convertir mensajes de audio a texto.
- Indexar audio para búsqueda.
- Crear resúmenes a partir de transcripciones.

## 5. Text-to-speech

```java
SpeechPrompt prompt = new SpeechPrompt("Welcome to Spring AI");
SpeechResponse response = speechModel.call(prompt);
```

TTS puede usarse para accesibilidad, asistentes de voz o generación de audio.

## 6. Generación de imágenes

```java
ImagePrompt prompt = new ImagePrompt(
    "A clean technical diagram of a RAG pipeline"
);

ImageResponse response = imageModel.call(prompt);
```

La generación de imágenes normalmente requiere proveedores cloud como OpenAI o Stability AI; Ollama no cubre este caso de forma equivalente en Spring AI.

## 7. Diseño de APIs multimodales

Ejemplo de endpoint:

```java
@PostMapping(value = "/vision/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public String analyze(@RequestPart MultipartFile file,
                      @RequestParam String question) {
    // Convert file to Resource or byte-backed Media
    // Send text + media to ChatClient
}
```

## 8. Consideraciones

- Tamaño máximo de archivos.
- Tipos MIME permitidos.
- Antivirus o validación de contenido.
- Privacidad de imágenes y audio.
- Costos de modelos multimodales.
- Latencia de subida y procesamiento.

## 9. Ideas clave

- Multimodalidad permite razonar sobre contenido no textual.
- `Media` conecta recursos binarios con prompts.
- Visión, transcripción, TTS e imágenes suelen depender del proveedor.
- Validar archivos es parte del diseño de seguridad.

---

**Siguiente:** [Módulo 13 — MCP →](13-mcp.md)
