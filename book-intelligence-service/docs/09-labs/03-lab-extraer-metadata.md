# Lab 03: Extraer metadata desde PDF o EPUB

## Objetivo

Subir un archivo y analizar la respuesta de metadata.

## Requisitos previos

- Servicio ejecutandose.
- Archivo `.pdf` o `.epub` de prueba.

## Comandos

```bash
curl -X POST http://localhost:8081/api/metadata/extract \
  -F "file=@/ruta/al/libro.pdf"
```

Para EPUB:

```bash
curl -X POST http://localhost:8081/api/metadata/extract \
  -F "file=@/ruta/al/libro.epub"
```

## Que observar

Revisar `title`, `authors`, `isbn10`, `isbn13`, `format`, `confidenceScore` y `warnings`.

## Preguntas para reflexionar

1. La metadata embebida coincide con el libro real?
2. Que advertencias aparecen si no hay ISBN?

## Posibles errores

- Formato no soportado.
- Archivo corrupto.
- Archivo mayor al limite configurado.

## Extensiones opcionales

- Cambiar `book-intelligence.upload.max-probe-pages`.
- Probar un PDF escaneado sin texto.
