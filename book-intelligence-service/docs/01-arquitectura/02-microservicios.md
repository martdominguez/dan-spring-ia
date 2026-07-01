# Microservicios y limites de dominio

## Objetivo

Explicar por que existe un microservicio separado de inteligencia y como se comunican los servicios sin romper sus limites.

## Explicacion conceptual

Un microservicio no es solo una aplicacion pequena: es una unidad con responsabilidad clara, ciclo de despliegue propio y datos protegidos por su API. Compartir base de datos entre servicios crea acoplamiento oculto porque un cambio de esquema rompe consumidores que no estaban modelados como clientes.

El patron correcto es que cada servicio publique capacidades por contratos explicitos. `book-catalog-service` publica endpoints de libros; `book-intelligence-service` consume esos endpoints para enriquecer, buscar o recomendar.

## Como se aplica en este proyecto

`CatalogClient` usa `WebClient` para llamar:

- `GET /api/books?q=...`
- `GET /api/books`
- `GET /api/books/isbn/{isbn}`

El servicio de inteligencia no importa repositorios ni entidades JPA del catalogo. Trabaja con `CatalogBook`, un DTO propio ubicado en `ApiDtos`.

```mermaid
sequenceDiagram
    participant INT as book-intelligence-service
    participant CAT as book-catalog-service
    participant DB as PostgreSQL
    INT->>CAT: GET /api/books?q=spring
    CAT->>DB: consulta repositorio
    DB-->>CAT: filas
    CAT-->>INT: CatalogBook[]
```

## Fragmento orientativo

```java
public List<CatalogBook> getAllBooksForIntelligence() {
    CatalogBook[] books = webClient.get()
        .uri("/api/books")
        .retrieve()
        .bodyToMono(CatalogBook[].class)
        .block();
    return books == null ? List.of() : List.of(books);
}
```

## Buenas practicas

- Consumir el catalogo por HTTP, no por su base de datos.
- Aislar DTOs de integracion.
- Manejar caidas del catalogo como `BAD_GATEWAY`.
- Agregar contract tests cuando el contrato entre servicios crezca.

## Errores comunes

- Reutilizar entidades JPA del catalogo en el servicio de inteligencia.
- Crear duplicados locales del estado del catalogo sin estrategia de sincronizacion.
- Ignorar timeouts en llamadas HTTP.

## Preguntas de repaso

1. Que problema resuelve `CatalogClient`?
2. Por que no conviene compartir repositorios entre microservicios?
3. Que pasa si el catalogo esta caido durante una busqueda semantica?

## Ejercicios sugeridos

1. Simular un error 503 del catalogo y observar la respuesta del servicio.
2. Agregar un campo opcional a `CatalogBook` y discutir compatibilidad.
