package com.redhat.exam;

import java.util.List;
import java.util.Map;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import io.quarkus.narayana.jta.runtime.TransactionConfiguration;
import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.rest.client.inject.RestClient;

// TODO 5: Complete REST, Security, Config, Fault Tolerance, Metrics & OTel annotations/logic
// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/parks")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class ParkResource {

    // TODO 5.1: Inject config property "exam.environment" (default "unknown")
    @ConfigProperty(name="exam.environment", defaultValue = "unknown" )
    String environment = "unknown";

    // TODO 5.2: Inject JsonWebToken, @RestClient WeatherClient, and MeterRegistry
    @Inject 
    JsonWebToken jwt;
    
    @Inject 
    @RestClient
    WeatherClient weatherClient;

    @Inject 
    MeterRegistry registry;


    // TODO 5.3: Add @GET and OpenAPI @Operation(summary = "List all parks")
    @GET 
    @Operation(summary = "List all parks")
    public List<Park> listAll() {
        return Park.listAll();
    }

    // TODO 5.3b: Expose GET /parks/search?city=...&region=...
    // - If region is not null and not blank, return Park.findByRegionName(region)
    // - Else if city is not null and not blank, return Park.findByCity(city)
    // - Otherwise, return Park.findOpenParks()

    @GET
    @Path("/search")
    public List<Park> search(@QueryParam("city") String city, @QueryParam("region") String region) {

        if (region != null && !region.isBlank()) {
            return Park.findByRegionName(region);
        } else if (city != null && !city.isBlank()) {
            return Park.findByCity(city);
        }
        return Park.findOpenParks();
    }

    // TODO 5.4: Add @POST, @RolesAllowed("Admin"), and @Transactional
    // Persist the park and return HTTP 201 Created with the persisted entity
    @Transactional 
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed("Admin")
    public Response create(Park park) {
        park.persist();
        return Response.status(Response.Status.CREATED).entity(park).build();
    }

    // TODO 5.5: Secure GET /parks/whoami with @RolesAllowed({"Admin", "Ranger"})
    // Extract:
    // - user from SecurityContext (ctx.getUserPrincipal().getName())
    // - isAdmin from SecurityContext (ctx.isUserInRole("Admin"))
    // - department from jwt.getClaim("department")
    // - zone from JsonObject profile = jwt.getClaim("profile") -> profile.getString("zone")
    // - env from injected @ConfigProperty environment
    @GET
    @Path("/whoami")
    @RolesAllowed({"Admin","Ranger"})    
    public Map<String, Object> whoAmI(@Context SecurityContext ctx) {

        String user = ctx.getUserPrincipal().getName();
        boolean isAdmin = ctx.isUserInRole("Admin");
        String department = jwt.getClaim("department");
        JsonObject profile = jwt.getClaim("profile");
        String zone = profile.getString("zone");


        return Map.of(
        "user", user,
        "isAdmin", isAdmin,
        "department", department,
        "zone", zone,
        "env", environment
        );
    }

    // TODO 5.6: Expose POST /parks/{id}/inspect
    // - Add @POST, @Path("/{id}/inspect"), @Blocking, @Transactional
    // - Add Fault Tolerance: @Timeout(500) and @Fallback(fallbackMethod = "inspectFallback")
    // - Add OpenTelemetry: @WithSpan("inspect-park-span") and @SpanAttribute("park.id") on id
    // - Increment Micrometer counter "inspections.count"
    @POST
    @Path("/{id}/inspect")
    @Timeout(500)
    @Fallback(fallbackMethod = "inspectFallback")
    @WithSpan("inspect-park-span")    
    @Blocking 
    @Transactional 
    public Uni<String> inspect(@SpanAttribute("park.id") @PathParam("id") Long id) {
        Park park = Park.<Park>findByIdOptional(id).orElseThrow(NotFoundException::new);
        return weatherClient.getWeatherStatus(park.city)
            .emitOn(Infrastructure.getDefaultWorkerPool())
            .onItem().transform(weather -> {
                registry.counter("inspections.count").increment();
                return park.name + ":" + weather;
            });
    }

    public Uni<String> inspectFallback(Long id) {
        return Uni.createFrom().item("FALLBACK:" + id);
    }
}
