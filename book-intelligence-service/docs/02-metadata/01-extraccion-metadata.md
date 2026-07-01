# Extraccion de metadata

## Objetivo

Comprender que metadata puede extraerse de archivos de libros y como el servicio elige la estrategia correcta.

## Explicacion conceptual

Metadata es informacion descriptiva sobre un recurso: titulo, autores, editorial, idioma, paginas, ISBN o formato. Puede estar embebida en el archivo o inferirse desde texto, nombre de archivo y fuentes externas.

La metadata embebida suele ser rapida de obtener, pero no siempre es confiable. Un PDF puede tener titulo generico como `Microsoft Word - final.docx`; un EPUB suele incluir un paquete OPF mas estructurado, pero tambien puede estar incompleto.

## Como se aplica en este proyecto

`MetadataExtractionService` recibe un `MultipartFile`, recorre los `BookMetadataExtractor` disponibles y usa el primero que soporte el archivo. Hoy existen extractores para PDF y EPUB.

```mermaid
flowchart TD
    UP[Multipart file] --> S[MetadataExtractionService]
    S --> PDF{termina en .pdf?}
    S --> EPUB{termina en .epub?}
    PDF -->|si| P[PdfMetadataExtractor]
    EPUB -->|si| E[EpubMetadataExtractor]
    PDF -->|no| ERR[UnsupportedBookFormatException]
```

## Fragmento orientativo

```java
return extractors.stream()
    .filter(extractor -> extractor.supports(file))
    .findFirst()
    .orElseThrow(...)
    .extract(file);
```

## Buenas practicas

- Devolver `confidenceScore` y `warnings`.
- Separar estrategias por formato.
- Tratar metadata como sugerencia, no como verdad.
- Limitar lectura de texto en archivos grandes.

## Errores comunes

- Asumir que todo PDF tiene titulo y autor correctos.
- Bloquear el flujo si no aparece ISBN.
- Mezclar parsing de archivos con controladores REST.

## Preguntas de repaso

1. Que diferencia hay entre metadata embebida e inferida?
2. Por que conviene una interfaz `BookMetadataExtractor`?
3. Que significa una confianza baja?

## Ejercicios sugeridos

1. Probar un PDF sin metadata embebida.
2. Agregar un warning cuando el titulo sea igual al nombre del archivo.
