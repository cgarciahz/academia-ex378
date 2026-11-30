# 🎯 Laboratorio Guiado EX378: Persistencia con Panache ORM (100% Java)

En este laboratorio practicarás exactamente las piezas de Panache evaluadas en el examen EX378:
- `@Entity` y `extends PanacheEntity` (Active Record)
- La trampa de eliminar el campo `public String id;` duplicado al extender `PanacheEntity`
- `@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)`
- `@Transactional` en `POST`, `PUT` y `DELETE`
- `Author.findAll(Sort.by(...)).page(pageIndex, pageSize).list()`
- `Author.<Author>findByIdOptional(id).orElseThrow(NotFoundException::new)`
- `newAuthor.persist()` y `Author.deleteById(id)`

*(El archivo `application.properties` ya está 100% preconfigurado con H2 en memoria para que no tengas que tocar nada de configuración ni levantar contenedores).*

---

## 📋 Archivos que debes completar

1. **[`Article.java`](src/main/java/com/redhat/training/editorial/Article.java)** (`TODO 1` y `TODO 1.1`):
   - Anotar con `@Entity` y extender `PanacheEntity`.
   - Declarar `public String title;` y `public int readingTimeMinutes;`.
2. **[`Author.java`](src/main/java/com/redhat/training/editorial/Author.java)** (`TODO 2`, `TODO 2.1` y `TODO 2.2`):
   - Anotar con `@Entity` y extender `PanacheEntity`.
   - **Eliminar** el campo `public String id;` (porque `PanacheEntity` ya provee `public Long id;`).
   - Anotar `public List<Article> articles;` con `@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)`.
3. **[`AuthorResource.java`](src/main/java/com/redhat/training/editorial/AuthorResource.java)** (`TODO 3` al `TODO 7`):
   - Completar `listAuthors`, `getAuthor`, `createAuthor`, `updateAuthor` y `deleteAuthor`.

---

## 🧪 Cómo probar tu progreso por etapas

```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Panache/lab-panache-guided"

# Etapa 1: Probar solo las entidades Article y Author (@Entity, PanacheEntity, @OneToMany)
mvn test -Dtest=Step1PanacheEntitiesTest

# Etapa 2: Probar todos los endpoints REST + Panache (Sort, page, @Transactional, persist, deleteById)
mvn test -Dtest=Step2PanacheRestCrudTest

# O correr todo junto:
mvn test
```
