# Dockerfile multi-stage

## Objetivo

Explicar como se construye una imagen reproducible para el servicio.

## Explicacion conceptual

Un Dockerfile multi-stage separa build y runtime. El stage de build contiene Maven y compila la aplicacion. El stage de runtime contiene solo un JRE y el JAR final. Esto reduce tamano y superficie de ataque.

No conviene copiar un JAR generado localmente porque la imagen dependeria del estado de la maquina del desarrollador. Construir dentro de Docker mejora reproducibilidad y CI.

## Como se aplica en este proyecto

El Dockerfile:

1. Usa `maven:3.9.9-eclipse-temurin-21` para build.
2. Copia wrapper y `pom.xml`.
3. Ejecuta `dependency:go-offline` para cache de capas.
4. Copia `src`.
5. Ejecuta `mvn clean package`.
6. Usa `eclipse-temurin:21-jre-alpine` como runtime.
7. Corre como usuario no root.

## Diagrama

```mermaid
flowchart TD
    POM[pom.xml + wrapper] --> DEPS[dependency:go-offline]
    SRC[src] --> BUILD[mvn clean package]
    BUILD --> JAR[Spring Boot JAR]
    JAR --> RUNTIME[JRE Alpine non-root]
```

## Buenas practicas

- Copiar dependencias antes de `src` para cache.
- Ejecutar tests durante build si el tiempo lo permite.
- Usar usuario no root.
- Copiar solo el artefacto necesario al runtime.

## Errores comunes

- Copiar `target/*.jar` local.
- Instalar Maven en la imagen final.
- Ejecutar como root sin necesidad.
- Romper cache copiando todo antes de descargar dependencias.

## Preguntas de repaso

1. Que problema resuelve multi-stage?
2. Por que se copia `pom.xml` antes de `src`?
3. Que ventaja tiene el usuario `spring`?

## Ejercicios sugeridos

1. Construir la imagen y comparar capas con `docker history`.
2. Agregar `.dockerignore` si no existe como mejora.
