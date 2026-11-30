# 📝 Simulacro Tipo Examen EX378 — Jakarta REST y OpenAPI (`reto-rest-openapi-examen`)

Completa los comentarios `// TODO:` en [`application.properties`](src/main/resources/application.properties) y [`CourseResource.java`](src/main/java/com/redhat/training/courses/CourseResource.java) cumpliendo las especificaciones exactas del examen:

---

## 📋 Especificaciones

1. **Propiedades de OpenAPI ([`application.properties`](src/main/resources/application.properties))**:
   - Configura el título del documento OpenAPI como `Training Courses API`.
   - Configura la versión del documento OpenAPI como `2.0.0`.
   - Configura Swagger UI para que se incluya siempre.

2. **Endpoints REST y Documentación OpenAPI ([`CourseResource.java`](src/main/java/com/redhat/training/courses/CourseResource.java))**:
   - Expón el recurso en la ruta `/courses` consumiendo y produciendo JSON.
   - `listCourses(String sortBy, int pageIndex, int pageSize)`:
     - Mapeado a `GET /courses`.
     - Recibe los query params `sortBy` (por defecto `"id"`), `pageIndex` (por defecto `"0"`) y `pageSize` (por defecto `"20"`).
     - Documentado en OpenAPI con el resumen `"Retrieves the list of courses"` y código de respuesta `"200"`.
   - `getCourse(Long id)`:
     - Mapeado a `GET /courses/{id}`.
     - Documentado en OpenAPI con el resumen `"Retrieves a single course"`.
     - Retorna el curso desde `store.findById(id)` o lanza un `404 Not Found` si no existe.
   - `createCourse(Course newCourse, @Context UriInfo uriInfo)`:
     - Mapeado a `POST /courses`.
     - Documentado en OpenAPI con:
       - Resumen: `"Registers a new course"`
       - Código de respuesta: `"201"`
       - Descripción de la respuesta: `"Course successfully registered"`
       - Cabecera `"id"` con descripción `"ID of the created course"` y esquema `Integer.class`
       - Cabecera `"location"` con descripción `"URI of the created course"` y esquema `String.class`
     - Guarda el curso con `store.create(newCourse)` y devuelve un `Response` `201 Created` con la URI del recurso creado en la cabecera `Location`, el ID en la cabecera `"id"`, y la entidad creada en el cuerpo.
   - `updateCourse(Long id, Course course)`:
     - Mapeado a `PUT /courses/{id}`.
     - Documentado en OpenAPI con el resumen `"Updates an existing course"`.
     - Actualiza el curso con `store.update(id, course)` o lanza un `404 Not Found` si no existe.
   - `deleteCourse(Long id)`:
     - Mapeado a `DELETE /courses/{id}`.
     - Documentado en OpenAPI con el resumen `"Removes a course"`.
     - Elimina el curso con `store.delete(id)` o lanza un `404 Not Found` si no existe.

---

## ✅ Cómo calificar tu solución

```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Rest-y-OpenAPI/reto-rest-openapi-examen"
mvn test
```
