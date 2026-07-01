# Tests unitarios

## Objetivo

Identificar que partes del proyecto conviene probar como unidades aisladas.

## Explicacion conceptual

Un test unitario verifica una pieza pequena sin infraestructura externa. Debe correr rapido y fallar por una razon clara. Es ideal para algoritmos de validacion, scoring, merge y fallback.

## Como se aplica en este proyecto

Buenos candidatos:

- `IsbnUtils`: normalizacion, ISBN-10, ISBN-13, regex.
- `EmbeddingService.cosine`: vectores simples y casos de cero.
- Merge de `EnrichmentService`.
- Fallback de `TagGenerationService` y `SummaryGenerationService`.

## Fragmento orientativo

```java
assertThat(IsbnUtils.isValid("978-0-13-468599-1")).isTrue();
assertThat(IsbnUtils.normalize("ISBN 0-306-40615-2")).isEqualTo("0306406152");
```

## Buenas practicas

- Cubrir bordes: null, vacio, formato invalido.
- Usar nombres de test que expliquen comportamiento.
- No levantar Spring si no hace falta.
- Mantener fixtures pequenos.

## Errores comunes

- Convertir todo test en `@SpringBootTest`.
- Probar implementacion privada en vez de comportamiento publico.
- Ignorar casos invalidos.

## Preguntas de repaso

1. Por que `IsbnUtils` es ideal para unit tests?
2. Cuando no conviene levantar contexto Spring?
3. Que casos de cosine similarity son importantes?

## Ejercicios sugeridos

1. Agregar tests para ISBN-10 con `X`.
2. Probar `cosine` con vector cero.
