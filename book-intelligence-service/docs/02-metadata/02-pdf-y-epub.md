# PDF y EPUB

## Objetivo

Comparar las dificultades de extraer metadata desde PDF y EPUB.

## Explicacion conceptual

PDF fue pensado para conservar apariencia visual. Puede contener metadata, pero no siempre representa bien la estructura del libro. Extraer texto puede producir saltos raros, encabezados repetidos o columnas mezcladas.

EPUB es un contenedor ZIP con archivos HTML/XML. Normalmente incluye un archivo OPF con elementos Dublin Core como `dc:title`, `dc:creator`, `dc:publisher`, `dc:language` y `dc:identifier`. Por eso suele ofrecer metadata mas estructurada.

## Como se aplica en este proyecto

`PdfMetadataExtractor` usa PDFBox:

- Carga el documento con `Loader.loadPDF`.
- Lee `PDDocumentInformation`.
- Extrae texto de las primeras paginas con `PDFTextStripper`.
- Busca ISBN en titulo, autor, asunto, primeras paginas y nombre del archivo.

`EpubMetadataExtractor` abre el EPUB como ZIP:

- Busca una entrada `.opf`.
- Parsea XML con `DocumentBuilderFactory`.
- Lee tags Dublin Core.
- Busca ISBN en `dc:identifier` y nombre del archivo.

## Diagrama

```mermaid
flowchart LR
    PDF[PDF] --> INFO[DocumentInformation]
    PDF --> TEXT[Primeras paginas]
    EPUB[EPUB ZIP] --> OPF[Archivo .opf]
    OPF --> DC[Dublin Core]
    INFO --> ISBN[Busqueda ISBN]
    TEXT --> ISBN
    DC --> ISBN
```

## Buenas practicas

- Leer solo las primeras paginas para deteccion rapida.
- Manejar archivos corruptos como `422 Unprocessable Entity`.
- No asumir que el EPUB siempre tiene OPF.
- Agregar tests con archivos minimos y casos incompletos.

## Errores comunes

- Extraer todo el texto de un PDF grande durante upload.
- Confiar en `producer` como editorial real.
- No proteger el parser XML ante entradas malformadas.

## Preguntas de repaso

1. Por que EPUB suele ser mas facil que PDF?
2. Que limitacion tiene leer solo las primeras paginas?
3. Que datos retorna actualmente cada extractor?

## Ejercicios sugeridos

1. Crear un EPUB de prueba con OPF incompleto.
2. Cambiar `max-probe-pages` y medir impacto en tiempo de extraccion.
