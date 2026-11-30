package com.redhat.training.billing;

import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/api/billing")
@Produces(MediaType.APPLICATION_JSON)
public class BillingResource {

    @Inject
    InvoiceService invoiceService;

    @GET
    @Path("/info")
    public Map<String, Object> getInfo() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("footerText", invoiceService.getFooterText());
        response.put("maxItems", invoiceService.getMaxItems());
        response.put("discountCoupon", invoiceService.getDiscountCouponOrDefault());
        return response;
    }

    @GET
    @Path("/audit/{key}")
    public Map<String, String> auditKey(@PathParam("key") String key) {
        return Map.of("key", key, "value", AuditConfigHelper.getRequiredProperty(key));
    }
}
