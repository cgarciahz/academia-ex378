# Academia EX378 — Preparación Práctica Red Hat Quarkus 3.8

Repositorio de estudio y práctica orientado a la certificación **Red Hat Certified Specialist in Cloud-native Development (EX378 / DO378)** con Quarkus 3.8.

Reúne **2 aplicaciones web interactivas** y **26 proyectos prácticos en Maven** organizados por tema, disponibles tanto en versión de práctica (`ejercicios/`) como resueltos y comentados (`ejercicios-resueltos/`).

---

## Aplicaciones Web Desplegadas

| Aplicación | Descripción | URL en vivo | Código fuente |
| :--- | :--- | :--- | :--- |
| **Academia EX378** | Guía de estudio por objetivos, diccionario de anotaciones, simulador de preguntas prácticas y seguimiento de progreso | https://academia-ex378.netlify.app | [`webapps/academia-ex378/`](webapps/academia-ex378/) |
| **Quarkilandia EX378** | Plataforma interactiva de repaso por mundos con tarjetas mnemotécnicas, patrones de código, cazador de bugs y material multimedia | https://quarkilandia-ex378.netlify.app | [`webapps/quarkilandia-ex378/`](webapps/quarkilandia-ex378/) |

---

## Estructura del Repositorio

```text
academia-ex378/
├── webapps/
│   ├── academia-ex378/        # Webapp principal desplegada en Netlify
│   └── quarkilandia-ex378/    # Webapp gamificada desplegada en Netlify
├── ejercicios/                # 26 laboratorios y simulacros para practicar (con application.properties listo para revisar)
└── ejercicios-resueltos/      # Los mismos 26 proyectos completamente resueltos y comentados
```

---

## Ejercicios Segmentados por Tema (26 proyectos)

1. **Configuración** (`Configuracion/`): 2 proyectos (práctica y reto de examen).
2. **REST y OpenAPI** (`Rest-y-OpenAPI/`): 2 proyectos (práctica y reto de examen).
3. **Persistencia con Panache** (`Panache/`): 3 proyectos (guiado, reto y Lab 2.9 `develop-review`).
4. **Programación Reactiva, Mutiny y REST Client** (`Reactivo-Mutiny-RestClient/`): 3 proyectos (entrenamiento paso a paso, guiado y reto).
5. **Mensajería Reactiva con Kafka** (`Kafka-Reactive-Messaging/`): 3 proyectos (planas, guiado y reto).
6. **Resiliencia y Health Checks** (`Resiliencia-y-Health/`): 2 proyectos (planas y reto).
7. **Seguridad JWT RBAC** (`Seguridad-JWT/`): 3 proyectos (planas, guiado y reto).
8. **Métricas Micrometer y OpenTelemetry** (`Metricas-y-OpenTelemetry/`): 3 proyectos (planas, guiado y reto).
9. **Proyecto Integrador Smart Parks** (`Comprehensive-Review-Smart-Parks/`): 1 laboratorio integrador de todos los objetivos.
10. **Refuerzo de Examen Real** (`Refuerzo-Examen-Real/`): 1 laboratorio enfocado en el termostato de Reactive Messaging y métricas Micrometer con tags y descripción.
11. **Simulacros de Examen Completo** (`simulacion-de-examenes/`): 3 simulacros integrales (`ex378-simulacro-1`, `ex378-simulacro-2` y `ex378-simulacro-3`) cubriendo los 11 objetivos oficiales.

---

## Cómo ejecutar los ejercicios

Requiere **Java 17** y **Podman** (para los proyectos con PostgreSQL Dev Services):

```bash
export DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock
export TESTCONTAINERS_RYUK_DISABLED=true
mvn test
```
