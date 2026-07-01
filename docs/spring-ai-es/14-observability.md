# Módulo 14 — Observabilidad

> Micrometer · métricas · tracing · OpenTelemetry · Zipkin · Grafana

## 1. Por qué observar aplicaciones de IA

Las aplicaciones con LLMs tienen fallas y costos distintos a una API tradicional:

- Latencia variable.
- Respuestas no determinísticas.
- Uso de tokens.
- Fallas de proveedor.
- Recuperación RAG deficiente.
- Tools lentas o con errores.

La observabilidad permite entender comportamiento real en producción.

## 2. Señales principales

| Señal | Pregunta que responde |
|-------|------------------------|
| Métricas | ¿Cuánto tarda? ¿Cuántos tokens consume? |
| Trazas | ¿Qué pasos ejecutó una solicitud? |
| Logs | ¿Qué ocurrió en un caso puntual? |
| Eventos | ¿Qué herramientas o advisors se usaron? |

## 3. Micrometer

Spring AI se integra con Micrometer para observaciones de llamadas a modelos, vector stores y tools.

Dependencias típicas:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

## 4. Actuator

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  endpoint:
    health:
      show-details: always
```

Endpoint:

```text
GET /actuator/prometheus
```

## 5. Tracing con Zipkin

```yaml
management:
  tracing:
    sampling:
      probability: 1.0
  zipkin:
    tracing:
      endpoint: http://localhost:9411/api/v2/spans
```

Docker Compose:

```yaml
services:
  zipkin:
    image: openzipkin/zipkin
    ports:
      - "9411:9411"
```

## 6. Prometheus y Grafana

```yaml
services:
  prometheus:
    image: prom/prometheus
    ports:
      - "9090:9090"

  grafana:
    image: grafana/grafana
    ports:
      - "3000:3000"
```

Prometheus recolecta métricas; Grafana las visualiza.

## 7. Convenciones personalizadas

Se pueden etiquetar observaciones con datos útiles:

- Nombre del modelo.
- Proveedor.
- Endpoint de aplicación.
- Tipo de operación: chat, embedding, vector search, tool.
- Resultado: éxito, timeout, error.

Evitar etiquetas de alta cardinalidad como prompt completo, usuario o IDs únicos.

## 8. Qué medir

| Área | Métricas útiles |
|------|-----------------|
| Chat | latencia, tokens entrada/salida, errores |
| RAG | `topK`, cantidad de documentos, score promedio |
| Tools | duración, errores, timeouts |
| Memoria | tamaño de historial, sesiones activas |
| Costos | tokens por endpoint o caso de uso |

## 9. Buenas prácticas

- No loguear prompts completos si pueden contener datos sensibles.
- Correlacionar trazas de LLM, RAG y tools.
- Crear dashboards por caso de uso.
- Alertar por latencia, error rate y consumo anómalo.
- Medir calidad además de métricas técnicas.

---

**Siguiente:** [Módulo 15 — Evaluación y testing →](15-evaluation-testing.md)
