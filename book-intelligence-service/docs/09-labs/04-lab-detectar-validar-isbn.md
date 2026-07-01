# Lab 04: Detectar y validar ISBN

## Objetivo

Probar normalizacion y validacion de ISBN usando el endpoint de enriquecimiento.

## Requisitos previos

- Servicio ejecutandose.
- Conectividad opcional para APIs externas.

## Comandos

```bash
curl http://localhost:8081/api/enrichment/isbn/9780134685991
```

Probar con guiones:

```bash
curl http://localhost:8081/api/enrichment/isbn/978-0-13-468599-1
```

Probar invalido:

```bash
curl http://localhost:8081/api/enrichment/isbn/123
```

## Que observar

Los ISBN validos se normalizan. Un ISBN invalido debe devolver Problem Details.

## Preguntas para reflexionar

1. Por que no alcanza con verificar longitud?
2. Que diferencia hay entre no encontrado e invalido?

## Posibles errores

- ISBN con checksum invalido.
- APIs externas sin datos para esa edicion.

## Extensiones opcionales

- Agregar casos nuevos en `IsbnUtilsTest`.
- Buscar ISBN dentro de un PDF del lab anterior.
