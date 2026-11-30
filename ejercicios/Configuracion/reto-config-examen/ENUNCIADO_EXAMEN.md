# 📝 Simulacro Tipo Examen EX378 — Configuración y Perfiles (`reto-config-examen`)

Tal como en el examen real **EX378**, el proyecto ya tiene la estructura de clases, métodos y comentarios `// TODO:` indicando **qué** se espera en cada lugar, pero **sin decirte qué anotación ni qué método de la API usar**.

---

## 📋 Especificaciones de la Tarea

Completa los `// TODO:` distribuidos en los siguientes 4 archivos:

1. **[`src/main/resources/application.properties`](src/main/resources/application.properties)**
   - Define las propiedades bajo el prefijo `billing`:
     - `company-name`: `RedHat Cloud`
     - `tax-rate`: `16` por defecto, `8` cuando se ejecute en el perfil de desarrollo y `21` cuando se ejecute en el perfil de pruebas.
     - `contact.email`: `billing@redhat.com`
   - Define la propiedad `invoice.footer-text` combinando expresiones de propiedades para que produzca el texto:
     `Issued by <valor de billing.company-name> - Mode: <valor de variable INVOICE_MODE, o "standard" por defecto>`

2. **[`BillingConfig.java`](src/main/java/com/redhat/training/billing/BillingConfig.java)**
   - Mapea la interfaz al prefijo `billing`.
   - Configura `autoApprove()` para que tome `true` por defecto si no está en `application.properties`.
   - Configura `currencyCode()` para que lea la propiedad llamada `billing.currency` y tome `USD` por defecto.

3. **[`InvoiceService.java`](src/main/java/com/redhat/training/billing/InvoiceService.java)**
   - Inyecta la interfaz `BillingConfig`.
   - Inyecta las propiedades `invoice.footer-text`, `invoice.max-items` (con valor por defecto `50`) e `invoice.discount-coupon` (opcional).
   - En `getDiscountCouponOrDefault()`, devuelve el cupón si está presente o `"NONE"` si no fue configurado.

4. **[`AuditConfigHelper.java`](src/main/java/com/redhat/training/billing/AuditConfigHelper.java)**
   - Resuelve los dos métodos estáticos obteniendo la configuración de forma programática (lookup) para `String` obligatorio y `Optional<Integer>`.

---

## ✅ Cómo calificar tu ejercicio

```bash
cd "/home/carlos/Documentos/Estudio Quarkus/reto-config-examen"
mvn test
```
