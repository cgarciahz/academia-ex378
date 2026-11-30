package com.redhat.training.planas;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * ============================================================================
 * PLANA 2: OPENTELEMETRY TRACING (@WithSpan, @SpanAttribute, Span.current())
 * ============================================================================
 * PLANTILLAS A MEMORIZAR:
 *
 * 1) Crear un Span hijo en un método CDI interno:
 *    @WithSpan("nombre-opcional-del-span")
 *    public String procesar(...) { ... }
 *
 * 2) Capturar el valor de un parámetro dentro del Span en Jaeger:
 *    @WithSpan("validar-pedido")
 *    public String validar(@SpanAttribute("order.id") String orderId) { ... }
 *
 * 3) Añadir un atributo por código al Span actual:
 *    Span.current().setAttribute("custom.tag", "valor");
 */
// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class Plana2OpenTelemetry {

    // TODO P2.1 (Repetición 1): Anota este método con @WithSpan (sin nombre personalizado)
    // y pon @SpanAttribute("user.id") delante del parámetro userId
    @WithSpan()
    public String pasoUno(@SpanAttribute("user.id") String userId) {
        return "PASO1:" + userId;
    }

    // TODO P2.2 (Repetición 2): Anota este método con @WithSpan("procesar-pago-span")
    // y pon @SpanAttribute("payment.amount") delante del parámetro amount
    @WithSpan("procesar-pago-span")
    public String pasoDos(@SpanAttribute("payment.amount") double amount) {
        // TODO P2.3: Añade al Span actual el atributo "payment.currency" = "USD" usando Span.current().setAttribute(...)
        return "PASO2:" + amount;
    }
}
