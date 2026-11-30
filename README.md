# 🎓 Academia EX378 — Preparación Completa Red Hat Quarkus 3.8

Repositorio integral de estudio, simulacros y laboratorios prácticos para la certificación **Red Hat Certified Specialist in Cloud-native Development (EX378 / DO378)**.

---

## 🌐 Aplicaciones Web Desplegadas (en vivo)

| Aplicación | Descripción | URL Desplegada | Carpeta en este Repo |
| :--- | :--- | :--- | :--- |
| **Academia EX378** | Guía de estudio por los 11 objetivos, diccionario de anotaciones, banco de preguntas prácticas y progreso en la nube (Netlify Blobs) | **[academia-ex378.netlify.app](https://academia-ex378.netlify.app)** | [`webapps/academia-ex378/`](webapps/academia-ex378/) |
| **Quarkilandia EX378** | Plataforma interactiva gamificada por mundos (tarjetas mnemotécnicas, patrones de código, cazador de bugs y podcast/video) | **[quarkilandia-ex378.netlify.app](https://quarkilandia-ex378.netlify.app)** | [`webapps/quarkilandia-ex378/`](webapps/quarkilandia-ex378/) |

---

## 📁 Estructura del Repositorio

```text
academia-ex378/
├── webapps/
│   ├── academia-ex378/        # Webapp principal desplegada en academia-ex378.netlify.app
│   └── quarkilandia-ex378/    # Webapp gamificada desplegada en quarkilandia-ex378.netlify.app
├── ejercicios/                # Laboratorios y simulacros con TODOs (application.properties ya resuelto y explicado)
├── ejercicios-resueltos/      # Los mismos 26 proyectos resueltos, probados y comentados con reglas de Scope CDI
├── netlify/functions/         # Función serverless de sincronización de progreso
└── netlify.toml               # Configuración de publicación Netlify (publish = "webapps/academia-ex378")
```

---

## 🧠 Reglas de Oro del Examen EX378 (Comentadas en todos los proyectos)

### 1. ¿Cuándo usar `@ApplicationScoped` vs `@RequestScoped`?
- **`@ApplicationScoped`** *(una sola instancia compartida para toda la app)*:
  - Servicios de negocio sin estado por usuario (`ParkGuard`, `CustomsService`, `LabService`).
  - Procesadores de **Reactive Messaging** (`@Incoming` / `@Outgoing` / `@Channel`).
  - **Health Checks** (`@Liveness` / `@Readiness`).
  - Clases con métricas globales (`Gauge` registrado en `@PostConstruct`) o `@CircuitBreaker`.
  - Fábricas de cabeceras (`ClientHeadersFactory`).
- **`@RequestScoped`** *(una instancia nueva por cada petición HTTP)*:
  - **OBLIGATORIO** en recursos REST (`@Path`) que inyectan **`JsonWebToken`** o **`@Claim`** (cada usuario trae su propio token y claims).

### 2. Propagación / Herencia de Headers en REST Client
Cuando un microservicio llama a otro mediante `@RegisterRestClient` y necesita propagar cabeceras entrantes (como `Authorization: Bearer ...`) o agregar cabeceras propias:
```java
@Path("/analyze")
@RegisterRestClient(configKey = "lab-api")
@RegisterClientHeaders(CustomHeadersFactory.class)
public interface LabClient { ... }
```
Ver ejemplo completo y probado en [`ejercicios-resueltos/simulacion-de-examenes/ex378-simulacro-3/`](ejercicios-resueltos/simulacion-de-examenes/ex378-simulacro-3/src/main/java/com/redhat/clinic/CustomHeadersFactory.java).

### 3. Sobre `application.properties` en el examen
> **Importante:** En el examen real normalmente **NO modificas `application.properties`** (ya viene preconfigurado).
> Sin embargo, **siempre debes leerlo primero** para copiar exactamente:
> - El `configKey` de `quarkus.rest-client.<configKey>.url`
> - El **nombre del canal** (NO el nombre del tópico de Kafka) en `mp.messaging.incoming/outgoing.<canal>` para evitar el error `has no downstream`
> - Las claves de `@ConfigProperty`, `mp.jwt.verify.issuer` y `quarkus.otel.service.name`.

### 4. Micrometer `Counter` con descripción + tags y Reactive Messaging (Termostato)
- **Descripción real (`# HELP` en Prometheus) + 2 tags:** `Counter.builder("...").description("...").tags("k1", "v1", "k2", "v2").register(registry).increment();`
- **Procesador directo (Termostato):** si el método ya retorna un objeto en sus `if/else` (y `return null` para filtrar), usa `@ApplicationScoped` + `@Incoming("canal")` + `@Outgoing("canal")` (sin `Emitter` ni `ack()`).
- **`Message<T>` manual:** si recibes `Message<T>`, retorna `CompletionStage<Void>` y termina con `return message.ack();`.
- Ver laboratorio dedicado: [`ejercicios/Refuerzo-Examen-Real/lab-termostato-y-metricas/`](ejercicios/Refuerzo-Examen-Real/lab-termostato-y-metricas/).

---

## 🛠️ Cómo ejecutar los ejercicios localmente (Java 17 + Podman)

```bash
sdk use java 17.0.12-tem
export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
export TESTCONTAINERS_RYUK_DISABLED=true
mvn test
```
