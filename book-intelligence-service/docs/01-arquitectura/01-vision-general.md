# Vision general de arquitectura

## Objetivo

Entender el rol de `book-intelligence-service` dentro de la plataforma y los limites que lo separan del catalogo.

## Explicacion conceptual

Una arquitectura cloud-native favorece servicios pequenos, configurables y reemplazables. No todo debe vivir en el servicio principal. Las capacidades de IA suelen tener latencia variable, dependencias externas y modelos que evolucionan rapido. Separarlas permite experimentar sin poner en riesgo el nucleo transaccional.

El dominio principal es el catalogo: libros, autores, editoriales, categorias, tags y estados de lectura. Las capacidades de inteligencia son derivadas: sugerir metadata, resumir, recomendar, buscar por significado y exponer herramientas a clientes MCP.

## Como se aplica en este proyecto

La estructura del paquete muestra la separacion:

- `controller`: API REST.
- `service`: casos de uso.
- `metadata`: estrategias PDF/EPUB.
- `integration.catalog`: cliente HTTP del catalogo.
- `integration.openlibrary` y `integration.googlebooks`: fuentes externas.
- `ai`: prompts, embeddings, resumenes, tags y recomendaciones.
- `mcp`: tools expuestas a clientes MCP.
- `exception`: errores con Problem Details.
- `config`: propiedades y clientes.

```mermaid
flowchart LR
    C[Controllers REST] --> S[Services]
    M[MCP Tools] --> S
    S --> AI[AI services]
    S --> META[Metadata extractors]
    S --> EXT[External APIs]
    S --> CAT[CatalogClient HTTP]
```

## Fragmento orientativo

```java
public class MetadataExtractionService {
    private final List<BookMetadataExtractor> extractors;

    public MetadataExtractionResponse extract(MultipartFile file) {
        return extractors.stream()
            .filter(extractor -> extractor.supports(file))
            .findFirst()
            .orElseThrow(...)
            .extract(file);
    }
}
```

## Buenas practicas

- Disenar limites por responsabilidad, no por tecnologia.
- Hacer que las integraciones externas sean reemplazables.
- Mantener servicios de aplicacion independientes de HTTP y MCP.
- Devolver respuestas explicables con confianza y warnings.

## Errores comunes

- Convertir el servicio de inteligencia en un segundo catalogo.
- Guardar estados criticos derivados de una respuesta de IA sin validacion.
- Acoplar controladores directamente a proveedores externos.

## Preguntas de repaso

1. Que parte de la plataforma contiene datos autoritativos?
2. Que paquetes tendrian que cambiar si se agrega otro formato de archivo?
3. Por que REST y MCP llaman a servicios comunes?

## Ejercicios sugeridos

1. Ubicar en el codigo tres casos de uso y mapear sus dependencias.
2. Proponer un nuevo extractor para MOBI sin cambiar controladores.
