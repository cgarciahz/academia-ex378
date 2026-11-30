# Refuerzo Examen Real — Termostato (Reactive Messaging) + Micrometer Counter/Tags

Ejercicio focalizado en los 2 patrones clave del examen real EX378:
1. **Micrometer `Counter` con descripción real (`# HELP`) y 2 tags**:
   - `Counter.builder(...).description(...).tags(...).register(registry).increment()`
   - `registry.counter(..., Tags.of("k1", "v1", "k2", "v2")).increment()`
   - `@Counted(value = "...", description = "...", extraTags = {"k1", "v1", "k2", "v2"})`
2. **SmallRye Reactive Messaging**:
   - Patrón procesador directo del **termostato** (`@ApplicationScoped` + `@Incoming` + `@Outgoing` con `if / else if` y filtrado devolviendo `null`, sin `Emitter` ni `ack()`).
   - Evitar `has no downstream` usando el nombre del **canal** (no del tópico Kafka) sin tocar `application.properties`.
   - Consumo con `Message<T>` (`CompletionStage<Void>` + `return message.ack();`).
   - Emisión imperativa con `@Channel` + `Emitter<T>`.

## Cómo ejecutar
```bash
sdk use java 17.0.12-tem
mvn test
```
*(No requiere Docker ni Podman: usa `smallrye-in-memory` en `%test`).*
