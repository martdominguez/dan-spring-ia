# OpenAPI y Swagger

## Objetivo

Entender como usar Swagger UI como documentacion ejecutable de la API.

## Explicacion conceptual

OpenAPI describe endpoints, parametros, cuerpos, respuestas y schemas. Swagger UI permite explorar y ejecutar la API desde el navegador. En proyectos educativos, esto facilita probar conceptos sin construir un frontend completo.

## Como se aplica en este proyecto

La dependencia `springdoc-openapi-starter-webmvc-ui` habilita Swagger UI. La ruta configurada es:

```text
http://localhost:8081/swagger-ui.html
```

Al levantar el servicio, los controladores y DTOs se descubren automaticamente. Para una API mas pulida, se pueden agregar anotaciones de descripcion y ejemplos.

## Buenas practicas

- Incluir ejemplos reales de requests.
- Documentar errores esperados.
- Mantener nombres de DTOs claros.
- Usar Swagger para pruebas manuales, no como reemplazo de tests.

## Errores comunes

- Asumir que documentacion generada implica buen contrato.
- No revisar schemas cuando se agregan campos.
- Exponer Swagger publicamente en produccion sin control.

## Preguntas de repaso

1. Que aporta OpenAPI al aprendizaje?
2. Que endpoint probarias primero?
3. Que anotaciones podrian mejorar la documentacion?

## Ejercicios sugeridos

1. Abrir Swagger UI y ejecutar `/api/health`.
2. Agregar ejemplos OpenAPI como siguiente evolucion.
