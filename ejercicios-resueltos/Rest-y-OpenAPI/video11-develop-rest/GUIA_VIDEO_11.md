# 🎬 Ejercicio Oficial del Video 11 (`develop-rest` — Páginas 70 a 79 del PDF)

Todos los archivos del ejercicio ya están creados con sus respectivos comentarios **`// TODO 1`** al **`// TODO 15`** para que solo tengas que abrirlos y completarlos.

---

## 📋 Lista de `TODO`s por Archivo

### Parte 1: Microservicio `expense-service`
1. **[`ExpenseService.java`](expense-service/src/main/java/com/redhat/training/ExpenseService.java)**:
   - **TODO 1**: Anotar la clase como un bean CDI de ámbito de aplicación.
   - **TODO 2**: Anotar `void init()` para que se ejecute automáticamente tras construirse el bean.
2. **[`ExpenseResource.java`](expense-service/src/main/java/com/redhat/training/ExpenseResource.java)**:
   - **TODO 3**: Exponer el recurso en `/expenses`.
   - **TODO 4**: Configurar consumo y producción de JSON.
   - **TODO 5**: Inyectar `ExpenseService`.
   - **TODO 6**: Exponer `list()` como `GET` devolviendo `expenseService.list()`.
   - **TODO 7**: Exponer `create(Expense expense)` como `POST` devolviendo `expenseService.create(expense)`.
   - **TODO 8**: Exponer `delete(UUID uuid)` como `DELETE` en la sub-ruta `"{uuid}"`, enlazando el parámetro de ruta y lanzando un `404` si `!expenseService.delete(uuid)`, o devolviendo `expenseService.list()`.
   - **TODO 9**: Exponer `update(Expense expense)` como `PUT` llamando a `expenseService.update(expense)`.

**Probar Parte 1**:
```bash
cd "/home/carlos/Documentos/Estudio Quarkus/ejercicios/Rest-y-OpenAPI/video11-develop-rest/expense-service"
mvn test
```

---

### Parte 2: Microservicio `expense-client`
1. **[`ExpenseServiceClient.java`](expense-client/src/main/java/com/redhat/training/client/ExpenseServiceClient.java)**:
   - **TODO 10**: Mapear la interfaz a la ruta `/expenses`.
   - **TODO 11**: Registrar la interfaz como REST Client con `configKey = "expense-service"`.
   - **TODO 12**: Anotar `getAll()` para hacer petición `GET`.
   - **TODO 13**: Anotar `create(Expense expense)` para hacer petición `POST`.
2. **[`ClientResource.java`](expense-client/src/main/java/com/redhat/training/service/ClientResource.java)**:
   - **TODO 14**: Inyectar el cliente REST `ExpenseServiceClient service;`.
3. **[`application.properties`](expense-client/src/main/resources/application.properties)**:
   - **TODO 15**: Configurar `quarkus.rest-client.expense-service.url=http://localhost:8080`.
