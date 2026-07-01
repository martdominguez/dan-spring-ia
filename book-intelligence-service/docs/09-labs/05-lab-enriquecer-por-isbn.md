# Lab 05: Enriquecer metadata usando Open Library y Google Books

## Objetivo

Consultar metadata externa por ISBN y analizar fusion de fuentes.

## Requisitos previos

- Servicio ejecutandose.
- Acceso a internet.

## Comandos

```bash
curl http://localhost:8081/api/enrichment/isbn/9780134685991 | jq
```

## Que observar

Revisar `source`, `confidenceScore`, `authors`, `categories`, `description` y `coverImageUrl`.

## Preguntas para reflexionar

1. Que fuente devolvio mas campos?
2. Como se deberia resolver una contradiccion entre fuentes?

## Posibles errores

- Sin conexion a internet.
- API externa devuelve datos parciales.
- ISBN valido pero no registrado.

## Extensiones opcionales

- Mockear una fuente con WireMock.
- Comparar tres ISBN y registrar diferencias.
