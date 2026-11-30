# 🎬 Laboratorio 2.9 Completo — Video 16 (`develop-review`: REST + Panache + OpenAPI)

* **Video de referencia:** [16.ch02s09 - Red Hat Cloud-native Microservices Development with Qu.mp4](../../../Certificacion%20Videos/16.ch02s09%20-%20Red%20Hat%20Cloud-native%20Microservices%20Development%20with%20Qu.mp4)
* **Páginas del PDF:** Páginas **106 a 116**.

---

## 📋 Checklist de `TODO 1` al `TODO 11` (100% en Java)

1. **[`Talk.java`](src/main/java/com/redhat/training/speaker/Talk.java)**:
   - **TODO 1**: `@Entity` y `extends PanacheEntity`.
   - **TODO 2**: Declarar `public String title;` y `public int duration;`.
2. **[`Speaker.java`](src/main/java/com/redhat/training/speaker/Speaker.java)**:
   - **TODO 3**: `@Entity` y `extends PanacheEntity`.
   - **TODO 4**: Eliminar `public String id;`.
   - **TODO 5**: Anotar `@OneToMany(cascade = CascadeType.ALL)` sobre `public List<Talk> talks;`.
3. **[`SpeakerResource.java`](src/main/java/com/redhat/training/speaker/SpeakerResource.java)**:
   - **TODO 6**: Eliminar `List<Speaker> speakers = new ArrayList<>();`.
   - **TODO 7**: Documentar `getSpeakers` con `@Operation(summary = "Retrieves the list of speakers")` y `@APIResponse(responseCode = "200")`.
   - **TODO 8**: Enlazar `@DefaultValue` + `@QueryParam` (`sortBy` = `"id"`, `pageIndex` = `"0"`, `pageSize` = `"25"`) y retornar `Speaker.findAll(Sort.by(filterSortBy(sortBy))).page(pageIndex, pageSize).list();`.
   - **TODO 9**: En `createSpeaker`, agregar `@Transactional`, `@Operation(summary = "Adds a speaker")` y `@APIResponse` (`responseCode = "201"`, `description = "Entity successfully created"`, `headers = { @Header("id", ...), @Header("location", ...) }`).
   - **TODO 10**: Reemplazar `speakers.add(newSpeaker)` por `newSpeaker.persist();`.
   - **TODO 11**: Crear el método `@DELETE @Path("/{id}") @Transactional public void deleteSpeaker(@PathParam("id") Long id)` que lance `NotFoundException` si `!Speaker.deleteById(id)`.

---

## ✅ Cómo calificar los 11 tests (10 de Panache/REST + 1 de OpenAPI)

```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Panache/video16-lab29-develop-review"
mvn test
```
