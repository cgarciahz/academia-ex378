package com.redhat.training.config;

import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Recurso REST para probar las 3 formas de obtener configuración desde HTTP / curl
 */
// MIRA: Recurso REST sin @RequestScoped explícito (Quarkus lo trata como singleton/@ApplicationScoped
// mientras no inyecte @Claim o estado por usuario; si inyectas JsonWebToken/@Claim, usa @RequestScoped).
@Path("/api/config")
@Produces(MediaType.APPLICATION_JSON)
public class ConfigResource {

    @Inject
    DirectConfigService directService;

    @Inject
    MappedConfigService mappedService;

    @GET
    @Path("/direct")
    public Map<String, Object> getDirectConfig() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("serviceName", directService.getServiceName());
        result.put("timeoutMs", directService.getTimeoutMs());
        result.put("token", directService.getTokenOrFallback());
        result.put("welcomeBanner", directService.getWelcomeBanner());
        result.put("maxRetries", directService.getMaxRetries());
        return result;
    }

    @GET
    @Path("/mapped")
    public Map<String, Object> getMappedConfig() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", mappedService.getSummary());
        if (mappedService.getConfig() != null) {
            GatewayConfig cfg = mappedService.getConfig();
            result.put("serviceName", cfg.serviceName());
            result.put("maxRetries", cfg.maxRetries());
            result.put("maintenanceMode", cfg.maintenanceMode());
            result.put("headerName", cfg.headerName());
            result.put("supportEmail", cfg.support().email());
            result.put("supportPhone", cfg.support().phone().orElse("N/A"));
        }
        return result;
    }

    @GET
    @Path("/lookup/{key}")
    public Response lookupKey(@PathParam("key") String key) {
        try {
            String value = ConfigLookupUtil.lookupRequiredString(key);
            if (value == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "Lookup returned null for key: " + key))
                        .build();
            }
            return Response.ok(Map.of("key", key, "value", value)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}
