# 🏆 Simulacro Tipo Examen EX378: Persistencia con Panache ORM (`reto-panache-examen`)

Completa de memoria los comentarios `// TODO:` en los 3 archivos Java (la base de datos H2 ya está preconfigurada en `application.properties`):

1. **[`Talk.java`](src/main/java/com/redhat/training/speaker/Talk.java)**:
   - Convertir en entidad JPA con Panache Active Record.
   - Declarar campos públicos `title` (`String`) y `duration` (`int`).
2. **[`Speaker.java`](src/main/java/com/redhat/training/speaker/Speaker.java)**:
   - Convertir en entidad JPA con Panache Active Record.
   - Eliminar el campo `public String id;` para usar el ID autogenerado de Panache.
   - Configurar la relación uno a muchos en cascada sobre `public List<Talk> talks;`.
3. **[`SpeakerResource.java`](src/main/java/com/redhat/training/speaker/SpeakerResource.java)**:
   - Eliminar la lista en memoria `speakers`.
   - `GET /speakers`: recibir query params `sortBy` (defecto `"id"`), `pageIndex` (defecto `"0"`) y `pageSize` (defecto `"25"`), y retornar los registros ordenados por `filterSortBy(sortBy)` y paginados.
   - `POST /speakers`: guardar `newSpeaker` dentro de una transacción.
   - `DELETE /speakers/{id}`: eliminar el registro por ID dentro de una transacción o lanzar `404 NotFoundException` si no existe.

---

## ✅ Cómo calificar tu simulacro (10 tests oficiales)

```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Panache/reto-panache-examen"
mvn test
```
