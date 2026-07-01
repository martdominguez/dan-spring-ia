# Deteccion, normalizacion y validacion de ISBN

## Objetivo

Entender que es un ISBN, como se valida y donde puede aparecer dentro de un libro digital.

## Explicacion conceptual

ISBN es un identificador internacional de libros. ISBN-10 usa 10 caracteres y permite `X` como digito de control final. ISBN-13 usa 13 digitos y normalmente comienza con `978` o `979`. Ambos tienen algoritmos de checksum que permiten detectar errores de tipeo.

Normalizar significa quitar separadores, espacios y prefijos para comparar el valor real. Por ejemplo, `ISBN 978-0-13-468599-1` se normaliza a `9780134685991`.

## Como se aplica en este proyecto

`IsbnUtils` centraliza:

- `normalize`.
- `normalizeOrThrow`.
- `isValid`, `isValidIsbn10`, `isValidIsbn13`.
- `findFirstValid`, que aplica una expresion regular y valida candidatos.

Los extractores buscan ISBN en:

- Metadata embebida.
- Primeras paginas del PDF.
- `dc:identifier` de EPUB.
- Nombre del archivo.

## Pseudocodigo

```text
para cada candidato encontrado:
  normalizar quitando todo excepto digitos y X
  si tiene 10 caracteres, aplicar checksum ISBN-10
  si tiene 13 digitos, aplicar checksum ISBN-13
  devolver el primer candidato valido
```

## Buenas practicas

- Validar checksum, no solo longitud.
- Guardar ISBN normalizado para comparar.
- Aceptar entradas con guiones y espacios.
- Distinguir `isbn10` e `isbn13` en la respuesta.

## Errores comunes

- Aceptar cualquier numero de 13 digitos como ISBN.
- Rechazar ISBN-10 con `X`.
- Mezclar ISBN impreso y electronico sin advertirlo.
- Usar ISBN como unica verdad cuando hay ediciones distintas.

## Preguntas de repaso

1. Que diferencia hay entre ISBN-10 e ISBN-13?
2. Por que la normalizacion debe ocurrir antes de validar?
3. En que lugares busca ISBN el servicio?

## Ejercicios sugeridos

1. Agregar tests para ISBN con guiones, espacios y `X`.
2. Probar un ISBN invalido en `/api/enrichment/isbn/{isbn}`.
