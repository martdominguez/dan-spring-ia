# Manejo de errores con Problem Details

## Objetivo

Estudiar como el servicio devuelve errores HTTP consistentes usando RFC 7807.

## Explicacion conceptual

Problem Details define un formato JSON para errores HTTP con campos como `type`, `title`, `status` y `detail`. Esto mejora la interoperabilidad porque los clientes no tienen que interpretar mensajes ad hoc.

## Como se aplica en este proyecto

`GlobalExceptionHandler` maneja:

- `BookIntelligenceException`.
- Errores de validacion.
- `MaxUploadSizeExceededException`.
- `WebClientRequestException`.

Ejemplo conceptual:

```json
{
  "type": "https://example.com/problems/invalid-isbn",
  "title": "Invalid ISBN",
  "status": 400,
  "detail": "..."
}
```

## Diagrama

```mermaid
flowchart LR
    EX[Exception] --> HANDLER[GlobalExceptionHandler]
    HANDLER --> PD[ProblemDetail]
    PD --> CLIENT[Cliente HTTP]
```

## Buenas practicas

- Mapear errores de dominio a status correctos.
- No filtrar stack traces al cliente.
- Usar `BAD_GATEWAY` para fallas downstream.
- Mantener mensajes utiles pero seguros.

## Errores comunes

- Responder siempre `500`.
- Devolver texto plano para algunos errores y JSON para otros.
- Exponer detalles internos de proveedores externos.
- No distinguir ISBN invalido de ISBN no encontrado.

## Preguntas de repaso

1. Que ventajas tiene Problem Details?
2. Que error aparece si el catalogo esta caido?
3. Que status se usa para archivo demasiado grande?

## Ejercicios sugeridos

1. Probar un ISBN invalido y revisar el JSON de error.
2. Agregar un `type` estable propio del proyecto.
